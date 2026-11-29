package Mensajeria;

import DTOS.PartidaDTO;

public interface IMensajeria {

    void enviar(PartidaDTO partida);

    void attach(IReceptorMensaje observador);

    void detach(IReceptorMensaje observador);
}
