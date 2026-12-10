package Mensajeria;

/**
 * Observador de Mensajería: recibe objetos, no bytes ni sockets.
 */
public interface IReceptorMensaje {

    /** Lee la foto durante el aviso si necesita usarla después en otro hilo. */

    void update(IConsultaMensaje consulta);

    /** Fallo local de transporte, identificado para descartar avisos de intentos anteriores. */
    default void falloEnvioRegistro(int idSolicitud, String motivo) { }
}
