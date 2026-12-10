package Ensamblador;

import Mensajeria.Mensajeria;
import Mensajeria.SerializadorMensajes;
import Directorio.DirectorioPares;
import Directorio.DireccionPar;
import Comunicacion.*;

/** Crea y conecta las instancias. No transporta ni interpreta mensajes. */
public class EnsambladorRed implements AutoCloseable {
    private final DireccionPar propia;
    private final IDispatcher dispatcher;
    private final Receptor receptor;
    private final ServidorTCP servidor;
    private final Mensajeria mensajeria;
    private final DirectorioPares directorio;
    private boolean iniciado;   
    private boolean cerrado;

    public EnsambladorRed(DireccionPar propia) {
        this(propia.ip(), propia.puerto(), propia.idPar());
    }

    public static EnsambladorRed paraRegistro(DireccionPar central) {
        // La ruta al Directorio determina qué interfaz debe anunciarse (también en LAN).
        try (var ruta = new java.net.DatagramSocket()) {
            ruta.connect(java.net.InetAddress.getByName(central.ip()), central.puerto());
            var red = new EnsambladorRed(ruta.getLocalAddress().getHostAddress(), 0,
                    java.util.concurrent.ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE));
            red.directorio.setServidor(central);
            return red;
        } catch (java.io.IOException e) {
            throw new IllegalStateException("No se pudo determinar la dirección local para el Directorio.", e);
        }
    }

    private EnsambladorRed(String ip, int puerto, int id) {
        directorio = new DirectorioPares();
        dispatcher = DispatcherFactory.crear();
        receptor = new Receptor();
        servidor = new ServidorTCP(puerto, receptor);
        try {
            if (puerto == 0) {
                servidor.iniciar();
                iniciado = true;
                puerto = servidor.getPuertoEscucha();
            }
            var propia = new DireccionPar(id, ip, puerto);
            this.propia = propia;
            mensajeria = new Mensajeria(propia, dispatcher, directorio, new SerializadorMensajes());
            receptor.attach(mensajeria);
        } catch (RuntimeException e) {
            servidor.cerrar();
            dispatcher.cerrar();
            throw e;
        }
    }

    public int getIdLocal() { return mensajeria.getIdLocal(); }
    public DireccionPar getPropia() { return new DireccionPar(getIdLocal(), propia.ip(), propia.puerto()); }
    public IDispatcher getDispatcher() { return dispatcher; }
    public Receptor getReceptor() { return receptor; }
    public DirectorioPares getDirectorio() { return directorio; }
    public Mensajeria getMensajeria() { return mensajeria; }

    public synchronized void iniciar() {
        if (cerrado) { throw new IllegalStateException("El ensamblador ya se cerró."); }
        if (iniciado) { return; }
        try {
            servidor.iniciar();
            iniciado = true;
        } catch (RuntimeException e) {
            close();
            throw e;
        }
    }

    @Override
    public void close() {
        synchronized (this) {
            if (cerrado) { return; }
            cerrado = true;
        }
        try {
            mensajeria.salirDelRegistro();
        } finally {
            servidor.cerrar();
            dispatcher.cerrar();
            receptor.detach(mensajeria);
        }
    }
}
