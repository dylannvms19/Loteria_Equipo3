package aplicacion;

import Directorio.DireccionPar;
import Directorio.DirectorioCentral;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

/** Localiza el Directorio y, para la demo local, inicia una JVM independiente si hace falta. */
final class ArranqueDirectorio {
    static DireccionPar conectar() throws IOException, InterruptedException {
        String host = System.getProperty("loteria.directorio.host", "127.0.0.1");
        int puerto = Integer.parseInt(System.getProperty("loteria.directorio.puerto", "6000"));
        var central = new DireccionPar(0, host, puerto);
        var destino = new InetSocketAddress(InetAddress.getByName(host), puerto);
        if (disponible(destino)) return central;
        if (!destino.getAddress().isLoopbackAddress() || puerto != 6000) {
            throw new IOException("El Directorio configurado en " + host + ":" + puerto + " no acepta conexiones.");
        }

        var java = Path.of(System.getProperty("java.home"), "bin", "java");
        var proceso = new ProcessBuilder(java.toString(), "-cp", System.getProperty("java.class.path"),
                DirectorioCentral.class.getName(), Integer.toString(puerto))
                .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
        proceso.getOutputStream().close();
        long limite = System.nanoTime() + TimeUnit.SECONDS.toNanos(8);
        do {
            // Si otro cliente ganó el puerto, su Directorio también es válido.
            if (disponible(destino)) return central;
            Thread.sleep(100);
        } while (System.nanoTime() < limite);
        throw new IOException("El Directorio local no llegó a estar disponible en " + host + ":" + puerto + ".");
    }

    private static boolean disponible(InetSocketAddress destino) throws IOException {
        try (var socket = new Socket()) {
            try {
                socket.connect(destino, 1500);
            } catch (ConnectException e) {
                return false;
            } catch (IOException e) {
                throw new IOException("No se pudo conectar con el Directorio en " + destino.getHostString()
                        + ":" + destino.getPort() + ". " + e.getMessage(), e);
            }
            socket.setSoTimeout(2000);
            long identificador;
            try {
                new DataOutputStream(socket.getOutputStream()).writeInt(0);
                identificador = new DataInputStream(socket.getInputStream()).readLong();
            } catch (IOException e) {
                throw servicioDesconocido(destino, e);
            }
            if (identificador == DirectorioCentral.IDENTIFICADOR) return true;
            if (identificador == 0x4C4F544544495201L) {
                throw new IOException("El Directorio en el puerto " + destino.getPort()
                        + " usa la versión anterior, que conserva los avatares al salir. "
                        + "Al terminar esa sesión, cierra ese Directorio una vez y vuelve a abrir Loteria_App.");
            }
            throw servicioDesconocido(destino, null);
        }
    }

    private static IOException servicioDesconocido(InetSocketAddress destino, IOException causa) {
        return new IOException("El puerto " + destino.getPort() + " de " + destino.getHostString()
                + " está ocupado y no respondió como Directorio de esta versión de Lotería.", causa);
    }
}
