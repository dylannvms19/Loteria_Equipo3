package Comunicacion;

import java.util.ArrayDeque;
import java.util.Queue;

/** El productor que encuentra la cola libre se encarga de notificar los envíos pendientes. */
public class Dispatcher implements IDispatcher {
    private final Queue<Envio> colaSalida = new ArrayDeque<>();
    private final IObservadorSalida observadorSalida;
    private boolean notificando;
    private boolean cerrado;

    public Dispatcher(IObservadorSalida observadorSalida) {
        if (observadorSalida == null) {
            throw new IllegalArgumentException("Falta el observador de salida.");
        }
        this.observadorSalida = observadorSalida;
    }

    @Override
    public void enviar(byte[] datos, String ip, int puerto) {
        Envio envio = new Envio(datos, ip, puerto);
        synchronized (colaSalida) {
            if (cerrado) {
                throw new IllegalStateException("Dispatcher cerrado.");
            }
            colaSalida.add(envio);
            if (notificando) {
                return;
            }
            notificando = true;
        }
        notificar();
    }

    private synchronized void notificar() {
        while (true) {
            Envio envio;
            synchronized (colaSalida) {
                envio = colaSalida.poll();
                if (envio == null) {
                    notificando = false;
                    return;
                }
            }
            try {
                observadorSalida.update(envio);
            } catch (RuntimeException e) {
                System.err.println("Falló el observador de salida: " + e.getMessage());
            }
        }
    }

    @Override
    public void cerrar() {
        synchronized (colaSalida) {
            if (cerrado) {
                return;
            }
            cerrado = true;
        }
        // Completa las notificaciones aceptadas antes de apagar el cliente en este hilo.
        notificar();
        observadorSalida.cerrar();
    }
}
