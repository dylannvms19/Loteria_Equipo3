package DTOS;

import Directorio.DireccionPar;

/** Aviso P2P enviado por el anfitrión a los pares ya admitidos cuando ingresa un nuevo jugador (CU2). */
public class AvisoIngreso implements IContenidoMensaje {

    private final JugadorDTO jugadorAdmitido;
    private final DireccionPar nuevoPar;
    private final PartidaDTO partida;

    public AvisoIngreso(JugadorDTO jugadorAdmitido, DireccionPar nuevoPar, PartidaDTO partida) {
        this.jugadorAdmitido = jugadorAdmitido;
        this.nuevoPar = nuevoPar;
        this.partida = partida;
    }

    public JugadorDTO getJugadorAdmitido() {
        return jugadorAdmitido;
    }

    public DireccionPar getNuevoPar() {
        return nuevoPar;
    }

    public PartidaDTO getPartida() {
        return partida;
    }
}
