
package Comunicacion;

/**
 * Observador de la cola de salida: recibe cada Envio que el Dispatcher retira.
 * 
 * @author Dylan
 */
public interface IObservadorSalida {
    void update(Envio envio);

    default void cerrar() { }
}