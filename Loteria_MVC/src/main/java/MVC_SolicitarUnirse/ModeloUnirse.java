package MVC_SolicitarUnirse;

import Comunicacion.ComunicacionUnirse;
import DTOS.EstadoUnion;
import DTOS.JugadorDTO;
import DTOS.PartidaDTO;
import DTOS.RespuestaUnirse;
import Dominio.IDominio;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo de presentación para CU2 (Solicitar unirse a partida).
 * No ejecuta reglas de negocio ni implementa interfaces de red; delega a IDominio y ComunicacionUnirse.
 */
public class ModeloUnirse implements IModeloUnirse {

    private final IDominio dominio;
    private final ComunicacionUnirse comunicacion;
    private final List<IVistaUnirse> observadores = new ArrayList<>();
    private final JugadorDTO jugadorLocal;

    private EstadoUnion estado = EstadoUnion.SIN_SOLICITAR;
    private PartidaDTO partida;
    private List<JugadorDTO> solicitudesPendientes = List.of();
    private String aviso = "Listo para solicitar ingreso a la partida.";
    private Runnable alCompletarCupo;
    private boolean inicioDisparado;

    public ModeloUnirse(IDominio dominio, ComunicacionUnirse comunicacion, JugadorDTO jugadorLocal) {
        if (dominio == null || comunicacion == null || jugadorLocal == null) {
            throw new IllegalArgumentException("ModeloUnirse requiere dominio, comunicación y jugador local.");
        }
        this.dominio = dominio;
        this.comunicacion = comunicacion;
        this.jugadorLocal = jugadorLocal;
        this.partida = dominio.getEstado();
        this.solicitudesPendientes = dominio.getSolicitudesPendientes();
        if (this.partida != null && this.partida.getAviso() != null && !this.partida.getAviso().isBlank()) {
            this.aviso = this.partida.getAviso();
        }
        this.comunicacion.conectarModelo(this);
    }

    /** Registra la transición automática a CU4/CU5 cuando se apruebe al 4to jugador (4/4). */
    public void setAlCompletarCupo(Runnable alCompletarCupo) {
        this.alCompletarCupo = alCompletarCupo;
    }

    // --- Acciones invocadas por ControlUnirse ---

    public void solicitarUnirse() {
        estado = EstadoUnion.ESPERANDO;
        aviso = "Solicitud enviada. Esperando aprobación del anfitrión...";
        comunicacion.enviarSolicitud(jugadorLocal);
        notificar();
    }

    public void aprobar(int idJugador) {
        EstadoUnion resultado = dominio.aprobarSolicitud(idJugador);
        partida = dominio.getEstado();
        solicitudesPendientes = dominio.getSolicitudesPendientes();
        aviso = partida.getAviso();
        comunicacion.responderSolicitud(idJugador, resultado, partida, aviso);
        if (resultado == EstadoUnion.APROBADA) {
            JugadorDTO admitido = partida.getJugadores().stream()
                    .filter(j -> j.getId() == idJugador)
                    .findFirst()
                    .orElse(null);
            if (admitido != null) {
                comunicacion.anunciarSalaActualizada(admitido, partida);
            }
        }
        notificar();
        verificarInicioAutomatico();
    }

    public void rechazar(int idJugador) {
        EstadoUnion resultado = dominio.rechazarSolicitud(idJugador);
        partida = dominio.getEstado();
        solicitudesPendientes = dominio.getSolicitudesPendientes();
        aviso = partida.getAviso();
        comunicacion.responderSolicitud(idJugador, resultado, null, "El anfitrión rechazó tu solicitud.");
        notificar();
    }

    // --- Eventos entrantes traducidos por ComunicacionUnirse ---

    public void procesarSolicitud(JugadorDTO solicitante) {
        if (solicitante == null) {
            return;
        }
        EstadoUnion resultado = dominio.registrarSolicitud(solicitante);
        if (resultado == EstadoUnion.ESPERANDO) {
            partida = dominio.getEstado();
            solicitudesPendientes = dominio.getSolicitudesPendientes();
            aviso = partida.getAviso();
            notificar();
        } else {
            String motivo = switch (resultado) {
                case PARTIDA_LLENA -> "La partida ya está llena (4/4).";
                case PARTIDA_INICIADA -> "La partida ya fue iniciada.";
                default -> "La solicitud no pudo ser registrada.";
            };
            comunicacion.responderSolicitud(solicitante.getId(), resultado, null, motivo);
        }
    }

    public void procesarRespuesta(RespuestaUnirse respuesta) {
        if (respuesta == null) {
            return;
        }
        estado = respuesta.getEstado();
        aviso = respuesta.getAviso();
        if (estado == EstadoUnion.APROBADA && respuesta.getPartida() != null) {
            dominio.incorporarEstadoRemoto(respuesta.getPartida());
            partida = dominio.getEstado();
        }
        notificar();
        verificarInicioAutomatico();
    }

    public void incorporarSala(PartidaDTO foto) {
        if (foto == null) {
            return;
        }
        dominio.incorporarEstadoRemoto(foto);
        partida = dominio.getEstado();
        aviso = partida.getAviso();
        notificar();
        verificarInicioAutomatico();
    }

    private void verificarInicioAutomatico() {
        if (!inicioDisparado && alCompletarCupo != null
                && partida != null && partida.getJugadores().size() >= 4) {
            inicioDisparado = true;
            alCompletarCupo.run();
        }
    }

    // --- Patrón Observer hacia IVistaUnirse ---

    public void attach(IVistaUnirse vista) {
        if (vista != null && !observadores.contains(vista)) {
            observadores.add(vista);
        }
    }

    public void detach(IVistaUnirse vista) {
        observadores.remove(vista);
    }

    public void notificar() {
        for (IVistaUnirse vista : List.copyOf(observadores)) {
            vista.update(this);
        }
    }

    // --- Consultas de solo lectura (IModeloUnirse) ---

    @Override
    public EstadoUnion getEstado() {
        return estado;
    }

    @Override
    public String getAviso() {
        return aviso;
    }

    @Override
    public List<JugadorDTO> getJugadores() {
        return partida == null ? List.of() : List.copyOf(partida.getJugadores());
    }

    @Override
    public List<JugadorDTO> getSolicitudesPendientes() {
        return List.copyOf(solicitudesPendientes);
    }
}
