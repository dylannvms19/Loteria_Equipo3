package DTOS;

import Directorio.DireccionPar;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Respuesta directa del anfitrión al solicitante tras evaluar su ingreso (CU2). */
public class RespuestaUnirse implements IContenidoMensaje {

    private final EstadoUnion estado;
    private final String aviso;
    private final PartidaDTO partida;
    private final List<DireccionPar> paresAdmitidos;

    public RespuestaUnirse(EstadoUnion estado, String aviso, PartidaDTO partida, List<DireccionPar> paresAdmitidos) {
        this.estado = estado;
        this.aviso = aviso;
        this.partida = partida;
        this.paresAdmitidos = paresAdmitidos == null
                ? Collections.emptyList()
                : new ArrayList<>(paresAdmitidos);
    }

    public EstadoUnion getEstado() {
        return estado;
    }

    public String getAviso() {
        return aviso;
    }

    public PartidaDTO getPartida() {
        return partida;
    }

    public List<DireccionPar> getParesAdmitidos() {
        return Collections.unmodifiableList(paresAdmitidos);
    }
}
