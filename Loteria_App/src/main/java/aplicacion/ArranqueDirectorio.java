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
    private static final int PUERTO_DIRECTORIO = 6000;
    private static final int PUERTO_DEMO_LOCAL = 16000;
    private static final long IDENTIFICADOR_ANTERIOR = 0x4C4F544544495201L;

    private enum EstadoDirectorio { AUSENTE, ACTUAL, ANTERIOR }

    static DireccionPar conectar() throws IOException, InterruptedException {
        String host = System.getProperty("loteria.directorio.host", "127.0.0.1");
        String puertoConfigurado = System.getProperty("loteria.directorio.puerto");
        int puerto = puertoConfigurado == null ? PUERTO_DIRECTORIO : Integer.parseInt(puertoConfigurado);
        var direccion = InetAddress.getByName(host);
        var central = new DireccionPar(0, host, puerto);
        var destino = new InetSocketAddress(direccion, puerto);
        var estado = consultar(destino);
        if (estado == EstadoDirectorio.ACTUAL) return central;

        if (direccion.isLoopbackAddress() && puertoConfigurado == null) {
            // Un solo puerto de arranque para la demo, incluso si el Directorio antiguo se cierra.
            central = new DireccionPar(0, host, PUERTO_DEMO_LOCAL);
            destino = new InetSocketAddress(direccion, central.puerto());
            estado = consultar(destino);
            if (estado == EstadoDirectorio.ACTUAL) return central;
        }
        if (estado == EstadoDirectorio.ANTERIOR) throw versionAnterior(destino);
        if (!direccion.isLoopbackAddress()
                || (puertoConfigurado != null && puerto != PUERTO_DIRECTORIO)) {
            throw new IOException("El Directorio configurado en " + host + ":" + puerto + " no acepta conexiones.");
        }

        iniciarLocal(destino);
        return central;
    }

    private static void iniciarLocal(InetSocketAddress destino) throws IOException, InterruptedException {
        var java = Path.of(System.getProperty("java.home"), "bin", "java");
        var proceso = new ProcessBuilder(java.toString(), "-cp", System.getProperty("java.class.path"),
                DirectorioCentral.class.getName(), Integer.toString(destino.getPort()))
                .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
        proceso.getOutputStream().close();
        long limite = System.nanoTime() + TimeUnit.SECONDS.toNanos(8);
        do {
            // Si otro cliente ganó el puerto, su Directorio también es válido.
            var estado = consultar(destino);
            if (estado == EstadoDirectorio.ACTUAL) return;
            if (estado == EstadoDirectorio.ANTERIOR) throw versionAnterior(destino);
            Thread.sleep(100);
        } while (System.nanoTime() < limite);
        throw new IOException("El Directorio local no llegó a estar disponible en " + destino + ".");
    }

    private static EstadoDirectorio consultar(InetSocketAddress destino) throws IOException {
        try (var socket = new Socket()) {
            try {
                socket.connect(destino, 1500);
            } catch (ConnectException e) {
                return EstadoDirectorio.AUSENTE;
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
            if (identificador == DirectorioCentral.IDENTIFICADOR) return EstadoDirectorio.ACTUAL;
            if (identificador == IDENTIFICADOR_ANTERIOR) return EstadoDirectorio.ANTERIOR;
            throw servicioDesconocido(destino, null);
        }
    }

    private static IOException versionAnterior(InetSocketAddress destino) {
        return new IOException("El Directorio en " + destino + " usa la versión anterior. "
                + "Para usar esa dirección, actualiza el Directorio configurado.");
    }

    private static IOException servicioDesconocido(InetSocketAddress destino, IOException causa) {
        return new IOException("El puerto " + destino.getPort() + " de " + destino.getHostString()
                + " está ocupado y no respondió como Directorio de esta versión de Lotería.", causa);
    }
}
