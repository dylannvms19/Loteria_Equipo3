package Mensajeria;

/**
 * Observador de Mensajería: recibe objetos, no bytes ni sockets.
 */
public interface IReceptorMensaje {

    /** Lee la foto durante el aviso si necesita usarla después en otro hilo. */

    void update(IConsultaMensaje consulta);
}
