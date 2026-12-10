package Directorio;

import Comunicacion.*;
import Mensajeria.SerializadorMensajes;
import java.net.BindException;
import java.util.concurrent.CountDownLatch;

public final class DirectorioCentral {
    /** Identificación del Directorio de Lotería y versión del protocolo. */
    public static final long IDENTIFICADOR = 0x4C4F544544495202L;

    public static void main(String[] args) throws InterruptedException {
        int puerto = args.length == 0 ? 6000 : Integer.parseInt(args[0]);
        try {
            iniciarServidor(puerto);
        } catch (IllegalStateException e) {
            if (!(e.getCause() instanceof BindException)) throw e;
            System.err.println("El puerto " + puerto + " está ocupado. Este Directorio no se inició.");
            System.err.println("Si ya tienes este Directorio abierto, abre Loteria_App para conectarte.");
            System.exit(1);
        }
    }

    private static void iniciarServidor(int puerto) throws InterruptedException {
        var salida = DispatcherFactory.crear();
        var receptor = new Receptor();
        receptor.attach(new ServicioDirectorio(new DirectorioPares(), salida, new SerializadorMensajes()));
        var servidor = new ServidorTCP(puerto, receptor, IDENTIFICADOR);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            servidor.cerrar();
            salida.cerrar();
        }));
        servidor.iniciar();
        System.out.println("Directorio central escuchando en " + servidor.getPuertoEscucha());
        new CountDownLatch(1).await();
    }

}
