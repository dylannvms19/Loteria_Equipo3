package DTOS;

import Directorio.DireccionPar;

/** Mensaje P2P enviado por un invitado al anfitrión para solicitar ingreso (CU2). */
public class SolicitudUnirse implements IContenidoMensaje {

    private final JugadorDTO solicitante;
    private final DireccionPar origen;

    public SolicitudUnirse(JugadorDTO solicitante, DireccionPar origen) {
        this.solicitante = solicitante;
        this.origen = origen;
    }

    public JugadorDTO getSolicitante() {
        return solicitante;
    }

    public DireccionPar getOrigen() {
        return origen;
    }
}
