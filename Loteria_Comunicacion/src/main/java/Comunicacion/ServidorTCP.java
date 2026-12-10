package Comunicacion;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

/** Escucha TCP y entrega cada mensaje completo al Receptor (entregar). */
public class ServidorTCP implements Runnable {
    private ServerSocket servidor;
    private Socket conexion;
    private final Receptor receptor;
    private final int puertoLocal;
    private final long identificadorServicio;
    private volatile boolean activo;
    private Thread hilo;

    public ServidorTCP(int puertoLocal, Receptor receptor) {
        this(puertoLocal, receptor, 0);
    }

    /** Un servicio identificado contesta una trama vacía antes de recibir mensajes de negocio. */
    public ServidorTCP(int puertoLocal, Receptor receptor, long identificadorServicio) {
        this.identificadorServicio = identificadorServicio;
        if (puertoLocal < 0 || puertoLocal > 65535 || receptor == null) {
            throw new IllegalArgumentException("Puerto o receptor inválidos.");
        }
        this.puertoLocal = puertoLocal;
        this.receptor = receptor;
    }

    public synchronized void iniciar() {
        if (activo) { return; }
        try {
            servidor = new ServerSocket();
            servidor.setReuseAddress(true);
            servidor.bind(new InetSocketAddress(puertoLocal));
        } catch (IOException e) {
            if (servidor != null) {
                try { servidor.close(); } catch (IOException ignorado) { }
            }
            throw new IllegalStateException("No se puede escuchar en " + puertoLocal, e);
        }
        activo = true;
        hilo = new Thread(this, "loteria-servidor-" + servidor.getLocalPort());
        hilo.setDaemon(true);
        hilo.start();
    }

    public synchronized int getPuertoEscucha() {
        if (!activo) throw new IllegalStateException("El servidor todavía no escucha.");
        return servidor.getLocalPort();
    }

    @Override
    public void run() {
        while (activo) {
            try (Socket entrante = servidor.accept()) {
                synchronized (this) {
                    if (!activo) { break; }
                    conexion = entrante;
                }
                entrante.setSoTimeout(2000);
                DataInputStream entrada = new DataInputStream(entrante.getInputStream());
                int longitud = entrada.readInt();
                if (longitud < 0 || longitud > Envio.MAX_BYTES) {
                    throw new IOException("Longitud inválida: " + longitud);
                }
                if (longitud == 0 && identificadorServicio != 0) {
                    new DataOutputStream(entrante.getOutputStream()).writeLong(identificadorServicio);
                    continue;
                }
                byte[] datos = new byte[longitud];
                entrada.readFully(datos);
                receptor.entregar(datos);
            } catch (IOException e) {
                if (activo) { System.err.println("Recepción TCP: " + e.getMessage()); }
            } finally {
                synchronized (this) { conexion = null; }
            }
        }
    }

    public void cerrar() {
        Thread trabajador;
        synchronized (this) {
            activo = false;
            trabajador = hilo;
            if (trabajador != null) { trabajador.interrupt(); }
            try { if (servidor != null) { servidor.close(); } }
            catch (IOException e) { System.err.println("Cierre de servidor: " + e.getMessage()); }
            try { if (conexion != null) { conexion.close(); } }
            catch (IOException e) { System.err.println("Cierre de conexión: " + e.getMessage()); }
        }
        if (trabajador != null && trabajador != Thread.currentThread()) {
            try { trabajador.join(2500); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
    }
}
