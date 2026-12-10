package Mensajeria;

import DTOS.PartidaDTO;
import DTOS.PeticionRegistroDTO;

/** Publica fotos a los demás pares y registra observadores de recepción. */
public interface IMensajeria {

    /** Prepara y encola la foto para los destinos del directorio local. */
    void enviar(PartidaDTO partida);

    void enviar(PeticionRegistroDTO peticion);

    void attach(IReceptorMensaje observador);

    void detach(IReceptorMensaje observador);
}
