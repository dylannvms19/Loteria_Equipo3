package Comunicacion;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Programa cada escritura TCP en el ejecutor de salida para conservar el orden fuera de Swing. */
public class ClienteTCP implements IObservadorSalida {
    private final ExecutorService escrituras = Executors.newSingleThreadExecutor(
            tarea -> new Thread(tarea, "loteria-escritura-tcp"));
    private Socket socket;
    private boolean cancelado;

    public ClienteTCP() { }

    @Override
    public void update(Envio envio) {
        escrituras.execute(() -> transmitir(envio));
    }

    private void transmitir(Envio envio) {
        byte[] datos = envio.getDatos();
        try (Socket conexion = new Socket()) {
            synchronized (this) {
                if (cancelado) {
                    return;
                }
                socket = conexion;
            }
            conexion.connect(new InetSocketAddress(envio.getIp(), envio.getPuerto()), 2000);
            DataOutputStream salida = new DataOutputStream(conexion.getOutputStream());
            // TCP es un flujo: primero se indica cuántos bytes tiene este mensaje.
            salida.writeInt(datos.length);
            salida.write(datos);
            salida.flush();
        } catch (IOException e) {
            System.err.println("No se pudo enviar a " + envio.getIp() + ":" + envio.getPuerto()
                    + ": " + e.getMessage());
        } finally {
            synchronized (this) { socket = null; }
        }
    }

    @Override
    public void cerrar() {
        escrituras.shutdown();
        try {
            if (escrituras.awaitTermination(2500, TimeUnit.MILLISECONDS)) {
                return;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        synchronized (this) {
            cancelado = true;
            escrituras.shutdownNow();
            if (socket != null) {
                try {
                    socket.close();
                } catch (IOException e) {
                    System.err.println("Cierre del cliente TCP: " + e.getMessage());
                }
            }
        }
    }
}
