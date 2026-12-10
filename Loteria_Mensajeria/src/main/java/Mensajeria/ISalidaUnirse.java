package Mensajeria;

import DTOS.EstadoUnion;
import DTOS.JugadorDTO;
import DTOS.PartidaDTO;

/** Contrato de salida y suscripción de Mensajería para CU2 (Solicitar unirse a partida). */
public interface ISalidaUnirse {

    void solicitarUnirse(JugadorDTO solicitante);

    void responderSolicitud(int idDestino, EstadoUnion estado, PartidaDTO partida, String aviso);

    void anunciarIngreso(JugadorDTO nuevoJugador, PartidaDTO partida);

    void attach(IReceptorUnirse observador);

    void detach(IReceptorUnirse observador);
}
