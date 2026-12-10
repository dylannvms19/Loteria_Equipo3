package Ensamblador;

import Comunicacion.ComunicacionUnirse;
import Comunicacion.ComunicacionSalaEspera;
import Dominio.IDominioSalaEspera;
import MVC_SalaEspera.ModeloSalaEspera;
import MVC_SalaEspera.ControlSalaEspera;
import MVC_SalaEspera.PanelInicioSala;
import java.awt.BorderLayout;
import Comunicacion.DispatcherFactory;
import Comunicacion.IDispatcher;
import Comunicacion.Receptor;
import Comunicacion.ServidorTCP;
import DTOS.ConfiguracionPartida;
import DTOS.JugadorDTO;
import DTOS.JugadorDTO.Avatar;
import Directorio.DireccionPar;
import Directorio.DirectorioPares;
import Dominio.IDominio;
import MVCRegistrarJugador.ModeloRegistro;
import MVC_SolicitarUnirse.ControlUnirse;
import MVC_SolicitarUnirse.ModeloUnirse;
import MVC_SolicitarUnirse.VistaAprobacion;
import MVC_SolicitarUnirse.VistaUnirse;
import MVC_SolicitarUnirse.VistaUnirseBase;
import Mensajeria.MensajeriaUnirse;
import Mensajeria.ProtocoloUnirse;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;


/**
 * Ensamblador dedicado exclusivamente al caso de uso CU2 (Solicitar unirse a partida).
 * Conecta Transporte TCP, DirectorioPares, MensajeriaUnirse, IDominio y MVC por inyección de dependencias.
 * Al aprobarse al 4to jugador (4/4), inicia automáticamente la partida en todos los pares (EnsambladorPartida).
 */
public class EnsambladorUnirse implements AutoCloseable {

    private final DireccionPar propia;
    private final DirectorioPares directorio;
    private final IDispatcher dispatcher;
    private final Receptor receptor;
    private final ServidorTCP servidor;
    private final MensajeriaUnirse mensajeria;
    private final IDominio dominio;
    private final ComunicacionUnirse comunicacion;
    private final ModeloUnirse modelo;
    private final ControlUnirse control;

    /**
     * Abre la sala de espera de CU2 reutilizando la red TCP, el Directorio y el IDominio de CU1 (Loteria.java).
     * Cuando se completa el cupo de 4 jugadores, inicia automáticamente la partida en los 4 pares.
     */
    public static void abrirDesdeRegistro(EnsambladorRed red, IDominio dominio, ModeloRegistro registro) {
        int idAnfitrion = registro.getIdAnfitrion();
        boolean esAnfitrion = red.getIdLocal() == idAnfitrion;
        String nombre = registro.getNombreLocal();
        String avatar = registro.getAvatarLocal();
        ConfiguracionPartida ajustes = registro.getAjustes() != null
                ? registro.getAjustes() : ConfiguracionPartida.PREDETERMINADA;

        DireccionPar propia = red.getPropia();
        red.getDirectorio().agregar(propia);
        if (registro.getDireccionAnfitrion() != null) {
            red.getDirectorio().agregar(registro.getDireccionAnfitrion());
        }

        MensajeriaUnirse msj = new MensajeriaUnirse(propia, idAnfitrion, red.getDispatcher(), red.getDirectorio(), new ProtocoloUnirse());
        red.getReceptor().attach(msj);

        JugadorDTO local = new JugadorDTO(propia.idPar(), nombre, List.of(), new boolean[0], 0, false);
        local.setAvatar(avatar);

        ComunicacionUnirse enlace = new ComunicacionUnirse(msj);
        ModeloUnirse mod = new ModeloUnirse(dominio, enlace, local);
        ControlUnirse ctrl = new ControlUnirse(mod);
        VistaUnirseBase vista = esAnfitrion
                ? new VistaAprobacion(ctrl, nombre, avatar)
                : new VistaUnirse(ctrl, nombre, avatar);

        ComunicacionSalaEspera votos = new ComunicacionSalaEspera(red.getMensajeria());
        ModeloSalaEspera sala = new ModeloSalaEspera((IDominioSalaEspera) dominio, votos);
        PanelInicioSala panel = new PanelInicioSala(new ControlSalaEspera(sala));
        vista.getContentPane().add(panel, BorderLayout.SOUTH);
        votos.conectarModelo(sala);
        red.getMensajeria().attach(votos);
        sala.attach(panel);

        final boolean[] iniciandoJuego = {false};
        sala.attach(consulta -> {
            List<JugadorDTO> jugadores = consulta.getJugadores();
            if (iniciandoJuego[0] || jugadores.size() < 2
                    || (!esAnfitrion && mod.getEstado() != DTOS.EstadoUnion.APROBADA)) return;
            if (jugadores.size() < 4 && !jugadores.stream().allMatch(JugadorDTO::isConfirmarInicio)) return;

            iniciandoJuego[0] = true;
            votos.conectarModelo(null);
            red.getMensajeria().detach(votos);
            enlace.cerrar();
            red.getReceptor().detach(msj);
            List<IDominio.Participante> participantes = jugadores.stream()
                    .map(j -> new IDominio.Participante(j.getId(), j.getNombre(), Avatar.desdeCodigo(j.getAvatar())))
                    .toList();
            dominio.prepararJugadores(participantes, idAnfitrion, ajustes);
            vista.dispose();
            EnsambladorIniciarPartida.abrirEnPartida(red, dominio, idAnfitrion);
            red.getMensajeria().enviar();
        });

        mod.attach(consulta -> {
            if (!iniciandoJuego[0] && (esAnfitrion || consulta.getEstado() == DTOS.EstadoUnion.APROBADA)) {
                sala.notificar();
            }
        });
        mod.attach(vista);
        vista.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                enlace.cerrar();
                red.getReceptor().detach(msj);
                if (!iniciandoJuego[0]) {
                    votos.conectarModelo(null);
                    red.getMensajeria().detach(votos);
                    new Thread(red::close, "cierre-unirse").start();
                }
            }
        });
        enlace.preparar();
        mod.notificar();
        vista.setLocationRelativeTo(null);
        vista.setVisible(true);
    }

    public EnsambladorUnirse(DireccionPar propia, DireccionPar anfitrion, String nombre, String avatar, boolean esAnfitrion) {
        this.propia = propia;
        this.directorio = new DirectorioPares();
        this.directorio.agregar(propia);
        if (anfitrion != null && !esAnfitrion) {
            this.directorio.agregar(anfitrion);
        }

        this.dispatcher = DispatcherFactory.crear();
        this.receptor = new Receptor();
        this.servidor = new ServidorTCP(propia.puerto(), receptor);
        this.mensajeria = new MensajeriaUnirse(propia, anfitrion != null ? anfitrion.idPar() : 1,
                dispatcher, directorio, new ProtocoloUnirse());
        this.receptor.attach(mensajeria);

        this.dominio = IDominio.paraRegistro(propia.idPar());
        this.dominio.registrarJugador(nombre, avatar);
        if (esAnfitrion) {
            this.dominio.crearPartida(ConfiguracionPartida.PREDETERMINADA);
        }

        JugadorDTO local = new JugadorDTO(propia.idPar(), nombre, List.of(), new boolean[0], 0, false);
        local.setAvatar(avatar);

        this.comunicacion = new ComunicacionUnirse(mensajeria);
        this.modelo = new ModeloUnirse(dominio, comunicacion, local);
        this.control = new ControlUnirse(modelo);
    }

    public void iniciarRed() {
        servidor.iniciar();
        comunicacion.preparar();
    }

    public VistaUnirseBase abrirVentana(boolean esAnfitrion, String nombre, String avatar, int x, int y) {
        iniciarRed();
        VistaUnirseBase vista = esAnfitrion
                ? new VistaAprobacion(control, nombre, avatar)
                : new VistaUnirse(control, nombre, avatar);
        modelo.attach(vista);
        vista.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                close();
            }
        });
        vista.setLocation(x, y);
        modelo.notificar();
        vista.setVisible(true);
        return vista;
    }

    public IDominio getDominio() { return dominio; }
    public ModeloUnirse getModelo() { return modelo; }
    public ControlUnirse getControl() { return control; }
    public DirectorioPares getDirectorio() { return directorio; }

    @Override
    public void close() {
        comunicacion.cerrar();
        receptor.detach(mensajeria);
        servidor.cerrar();
        dispatcher.cerrar();
    }
}
