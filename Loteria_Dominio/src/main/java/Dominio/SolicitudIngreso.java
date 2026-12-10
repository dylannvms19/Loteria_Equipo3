package Dominio;

import java.time.LocalDateTime;

/** Entidad de dominio que representa una solicitud de ingreso a la partida (CU2). */
class SolicitudIngreso {

    private final Jugador solicitante;
    private EstadoSolicitud estado;
    private final LocalDateTime fechaSolicitud;

    SolicitudIngreso(Jugador solicitante) {
        if (solicitante == null) {
            throw new IllegalArgumentException("El solicitante no puede ser nulo.");
        }
        this.solicitante = solicitante;
        this.estado = EstadoSolicitud.PENDIENTE;
        this.fechaSolicitud = LocalDateTime.now();
    }

    public Jugador getSolicitante() {
        return solicitante;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }

    public boolean isPendiente() {
        return estado == EstadoSolicitud.PENDIENTE;
    }

    public void aprobar() {
        this.estado = EstadoSolicitud.APROBADA;
    }

    public void rechazar() {
        this.estado = EstadoSolicitud.RECHAZADA;
    }
}
