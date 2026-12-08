package Comunicacion;

import java.nio.ByteBuffer;
import java.util.HashSet;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.IntStream;

public class PruebaDispatcherConcurrente {
    public static void main(String[] args) throws Exception {
        var vistos = new ConcurrentLinkedQueue<Integer>();
        var dispatcher = new Dispatcher(envio -> vistos.add(ByteBuffer.wrap(envio.getDatos()).getInt()));
        int total = 5000;
        IntStream.range(0, total).parallel().forEach(i ->
                dispatcher.enviar(ByteBuffer.allocate(4).putInt(i).array(), "localhost", 6000));
        dispatcher.cerrar();
        if (vistos.size() != total || new HashSet<>(vistos).size() != total) {
            throw new AssertionError("Envíos perdidos o repetidos");
        }
        System.out.println("5000 envíos concurrentes recibidos exactamente una vez.");
        verificarCierreDuranteUpdate();
    }

    private static void verificarCierreDuranteUpdate() throws Exception {
        var dentroDeUpdate = new CountDownLatch(1);
        var continuar = new CountDownLatch(1);
        var cerradoPor = new AtomicReference<Thread>();
        var dispatcher = new Dispatcher(new IObservadorSalida() {
            @Override
            public void update(Envio envio) {
                dentroDeUpdate.countDown();
                try {
                    if (!continuar.await(5, TimeUnit.SECONDS)) {
                        throw new AssertionError("Tiempo agotado dentro de update");
                    }
                } catch (InterruptedException e) {
                    throw new AssertionError(e);
                }
            }

            @Override
            public void cerrar() {
                cerradoPor.set(Thread.currentThread());
            }
        });
        Thread productor = new Thread(() -> dispatcher.enviar(new byte[1], "localhost", 6000));
        Thread cierre = new Thread(dispatcher::cerrar);
        productor.start();
        try {
            if (!dentroDeUpdate.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError("El productor no llegó a update");
            }
            cierre.start();
            cierre.join(250);
        } finally {
            continuar.countDown();
        }
        cierre.join(5000);
        productor.join(5000);
        if (cierre.isAlive() || productor.isAlive() || cerradoPor.get() != cierre) {
            throw new AssertionError("El recurso debe cerrarse en el hilo de cierre");
        }
        System.out.println("El hilo de cierre conserva el cierre durante una notificación concurrente.");
    }
}
