package Comunicacion;

/**
 * Contrato para solicitar envíos; no conoce cartas, jugadores ni directorios.
 */
public interface IDispatcher {

    void enviar(byte[] datos, String ip, int puerto);

    /** Las salidas asíncronas pueden informar un fallo posterior al encolado. */
    default void enviarConAviso(byte[] datos, String ip, int puerto, java.util.function.Consumer<String> alFallar) {
        enviar(datos, ip, puerto);
    }

    void cerrar();
}
