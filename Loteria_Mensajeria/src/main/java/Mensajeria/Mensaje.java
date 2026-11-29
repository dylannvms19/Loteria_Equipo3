package Mensajeria;

import DTOS.PartidaDTO;
import java.io.Serializable;

/** Contiene una foto de partida, su remitente y el ID de envío local a ese remitente. */
public class Mensaje implements Serializable {

    private int id;
    private int idRemitente;
    private PartidaDTO partida;

    public Mensaje() {
    }

    public Mensaje(int id, int idRemitente, PartidaDTO partida) {
        this.id = id;
        this.idRemitente = idRemitente;
        this.partida = partida;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdRemitente() {
        return idRemitente;
    }

    public void setIdRemitente(int idRemitente) {
        this.idRemitente = idRemitente;
    }

    public PartidaDTO getPartida() {
        return partida;
    }

    public void setPartida(PartidaDTO partida) {
        this.partida = partida;
    }
}
