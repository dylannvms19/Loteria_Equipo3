package Mensajeria;

/**
 * Observador de Mensajería: recibe objetos, no bytes ni sockets.
 */
public interface IReceptorMensaje {

    void update(IConsultaMensaje consulta);
}
