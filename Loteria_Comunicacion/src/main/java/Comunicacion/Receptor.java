package Comunicacion;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Recibe bytes de ServidorTCP (entregar), los pasa por su cola de entrada y
 * notifica a los observadores. No tiene hilo propio: trabaja en el de quien entrega.
 */
public class Receptor {
    private final BlockingQueue<byte[]> colaEntrada = new LinkedBlockingQueue<byte[]>();
    private final List<IReceptorExterno> observadores = new ArrayList<IReceptorExterno>();

    public void entregar(byte[] datos) {
        if (datos == null) { throw new IllegalArgumentException("Datos nulos."); }
        try { colaEntrada.put(datos); }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        procesarPendientes();
    }

    /** synchronized: si dos hilos entregan a la vez, los observadores reciben en el orden de la cola. */
    private synchronized void procesarPendientes() {
        byte[] datos;
        while ((datos = colaEntrada.poll()) != null) {
            notificar(datos);
        }
    }

    private void notificar(byte[] datos) {
        List<IReceptorExterno> copia;
        synchronized (this) { copia = new ArrayList<IReceptorExterno>(observadores); }
        for (IReceptorExterno observador : copia) {
            try { observador.recibir(Arrays.copyOf(datos, datos.length)); }
            catch (RuntimeException e) {
                System.err.println("Falló un observador: " + e.getMessage());
            }
        }
    }

    public synchronized void attach(IReceptorExterno observador) {
        if (observador == null) { throw new IllegalArgumentException("Observador nulo."); }
        if (!observadores.contains(observador)) { observadores.add(observador); }
    }

    public synchronized void detach(IReceptorExterno observador) {
        observadores.remove(observador);
    }
}

