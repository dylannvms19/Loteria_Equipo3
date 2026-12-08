package Ensamblador;

import Mensajeria.Mensajeria;
import Mensajeria.SerializadorMensajes;
import Directorio.DirectorioPares;
import Directorio.DireccionPar;
import Comunicacion.*;

/** Crea y conecta las instancias. No transporta ni interpreta mensajes. */
public class EnsambladorRed implements AutoCloseable {
    private final int idLocal;
    private final IDispatcher dispatcher;
    private final Receptor receptor;
    private final ServidorTCP servidor;
    private final Mensajeria mensajeria;
    private final DirectorioPares directorio;
    private boolean iniciado;   
    private boolean cerrado;

    public EnsambladorRed(DireccionPar propia) {
        idLocal = propia.idPar();
        directorio = new DirectorioPares();
        dispatcher = DispatcherFactory.crear();
        receptor = new Receptor();
        servidor = new ServidorTCP(propia.puerto(), receptor);
        mensajeria = new Mensajeria(propia.idPar(), dispatcher, directorio, new SerializadorMensajes());
        receptor.attach(mensajeria);
    }

    public int getIdLocal() { return idLocal; }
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
        servidor.cerrar();
        dispatcher.cerrar();
        receptor.detach(mensajeria);
    }
}
