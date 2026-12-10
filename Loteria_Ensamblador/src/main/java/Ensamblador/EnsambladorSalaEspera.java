package Ensamblador;

import Comunicacion.ComunicacionSalaEspera;
import Comunicacion.ComunicacionPartida;
import DTOS.JugadorDTO;
import Dominio.IDominioSalaEspera;
import Dominio.IDominio;
import MVC_SalaEspera.ControlSalaEspera;
import MVC_SalaEspera.ModeloSalaEspera;
import MVC_SalaEspera.VistaSalaEspera;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

public final class EnsambladorSalaEspera {

    private final EnsambladorRed red;

    public EnsambladorSalaEspera(EnsambladorRed red) {
        this.red = red;
    }

    /** Prueba independiente del CU3: al confirmar el inicio abre Jugar con un dominio nuevo. */
    public VistaSalaEspera abrir(List<JugadorDTO> jugadores) {
        return abrir(jugadores, () -> {
            List<IDominio.Participante> participantes = new ArrayList<>();
            for (JugadorDTO jugador : jugadores) {
                participantes.add(new IDominio.Participante(jugador.getId(), jugador.getNombre(),
                        jugador.getAvatar() == null ? null : JugadorDTO.Avatar.valueOf(jugador.getAvatar())));
            }
            int anfitrion = participantes.getFirst().id();
            IDominio partida = IDominio.crear(participantes, red.getIdLocal() == anfitrion);
            new EnsambladorPartida(red).abrir(partida, anfitrion,
                    new ComunicacionPartida(red.getMensajeria()));
        });
    }

    /**
     * Integración: abre la sala de espera y, cuando todos confirman el inicio,
     * ejecuta lo que sigue (el CU4 Iniciar partida).
     */
    public VistaSalaEspera abrir(List<JugadorDTO> jugadores, Runnable alConfirmarInicio) {
        IDominioSalaEspera dominio = IDominioSalaEspera.crear(jugadores, red.getIdLocal());
        ComunicacionSalaEspera enlace = new ComunicacionSalaEspera(red.getMensajeria());
       
        ModeloSalaEspera modelo = new ModeloSalaEspera(dominio, enlace);
        ControlSalaEspera control = new ControlSalaEspera(modelo);
        VistaSalaEspera vista = new VistaSalaEspera(control);
        
        vista.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent evento) {
                modelo.detach(vista);
                red.getMensajeria().detach(enlace);
                enlace.conectarModelo(null);
                if (vista.isInicioConfirmado()) {
                    alConfirmarInicio.run();
                } else {
                    red.close();
                }
            }
        });
        modelo.attach(vista);
        enlace.conectarModelo(modelo);
        red.getMensajeria().attach(enlace);
        modelo.notificar();
        if (vista.isDisplayable()) {
            vista.setVisible(true);
        }
        return vista;
    }

}
