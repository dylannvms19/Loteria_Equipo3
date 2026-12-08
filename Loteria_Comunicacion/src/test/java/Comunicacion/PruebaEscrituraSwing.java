package Comunicacion;

import java.io.DataInputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;

/** Mantiene al destino sin aceptar ni leer hasta que el EDT procese el evento siguiente. */
public class PruebaEscrituraSwing {
    public static void main(String[] args) throws Exception {
        IDispatcher salida = DispatcherFactory.crear();
        try (ServerSocket lento = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            lento.setSoTimeout(5000);
            var siguienteEvento = new CountDownLatch(1);
            int total = 12;
            SwingUtilities.invokeLater(() -> {
                byte[] trama = new byte[Envio.MAX_BYTES];
                for (int i = 0; i < total; i++) {
                    trama[0] = (byte) i;
                    salida.enviar(trama, lento.getInetAddress().getHostAddress(), lento.getLocalPort());
                }
                SwingUtilities.invokeLater(siguienteEvento::countDown);
            });
            if (!siguienteEvento.await(2, TimeUnit.SECONDS)) {
                throw new AssertionError("Swing quedó esperando al destino");
            }
            for (int i = 0; i < total; i++) {
                try (Socket entrante = lento.accept()) {
                    entrante.setSoTimeout(5000);
                    var entrada = new DataInputStream(entrante.getInputStream());
                    if (entrada.readInt() != Envio.MAX_BYTES || entrada.readByte() != i) {
                        throw new AssertionError("La trama llegó incompleta o desordenada");
                    }
                    entrada.skipNBytes(Envio.MAX_BYTES - 1);
                }
            }
        } finally {
            salida.cerrar();
        }
        System.out.println("Swing respondió con el destino detenido y las 12 tramas llegaron en orden.");
    }
}
