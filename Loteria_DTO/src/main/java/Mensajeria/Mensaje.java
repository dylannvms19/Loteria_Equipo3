package Mensajeria;

import DTOS.PartidaDTO;
import DTOS.IContenidoMensaje;
import java.io.Serializable;

/** Sobre compartido por los pares y el Directorio central. */
public class Mensaje implements Serializable {

    private int id;
    private int idRemitente;
    private IContenidoMensaje contenido;

    public Mensaje() {
    }

    public Mensaje(int id, int idRemitente, IContenidoMensaje contenido) {
        this.id = id;
        this.idRemitente = idRemitente;
        this.contenido = contenido;
    }

    public IContenidoMensaje getContenido() { return contenido; }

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
        return contenido instanceof PartidaDTO partida ? partida : null;
    }

    public void setPartida(PartidaDTO partida) {
        this.contenido = partida;
    }
}
