package Comunicacion;

import java.io.IOException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Cola de salida con un único trabajador. El trabajador se inicia en el
 * constructor, retira cada Envio y lo notifica a su IObservadorSalida.
 */
public class Dispatcher implements IDispatcher {
    private final BlockingQueue<Envio> colaSalida = new LinkedBlockingQueue<Envio>();
    private final IObservadorSalida observadorSalida;
    private volatile boolean activo;
    private final Thread hilo;

    public Dispatcher(IObservadorSalida observadorSalida) {
        if (observadorSalida == null) { throw new IllegalArgumentException("Falta el observador de salida."); }
        this.observadorSalida = observadorSalida;
        this.activo = true;
        this.hilo = new Thread(new Runnable() {
            @Override
            public void run() { trabajar(); }
        }, "loteria-dispatcher");
        this.hilo.setDaemon(true);
        this.hilo.start();
    }

    /** Encola un Envio (una llamada por destinatario). */
    @Override
    public void enviar(byte[] datos, String ip, int puerto) {
        if (!activo) { throw new IllegalStateException("Dispatcher cerrado."); }
        Envio envio = new Envio(datos, ip, puerto);
        try { colaSalida.put(envio); }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Envío interrumpido.", e);
        }
    }

    private void trabajar() {
        while (activo) {
            try { notificar(colaSalida.take()); }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void notificar(Envio envio) {
        try { observadorSalida.update(envio); }
        catch (RuntimeException e) {
            System.err.println("Falló el observador de salida: " + e.getMessage());
        }
    }

    /** No está en el diagrama: espera hasta 2.5 s lo encolado y detiene al trabajador. */
    public void cerrar() {
        long fin = System.nanoTime() + 2500000000L;
        while (hilo.isAlive() && !colaSalida.isEmpty() && System.nanoTime() < fin) {
            try { Thread.sleep(20); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); break; }
        }
        activo = false;
        hilo.interrupt();
        if (hilo != Thread.currentThread()) {
            try { hilo.join(2500); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
    }
}

