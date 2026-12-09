package Mensajeria;

import Comunicacion.IDispatcher;
import Comunicacion.IReceptorExterno;
import DTOS.PartidaDTO;
import Directorio.DireccionPar;
import Directorio.IDirectorioPares;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Serializa las fotos para los demás pares y notifica a los observadores de
 * cada sobre recibido.
 */
public class Mensajeria implements IMensajeria, IReceptorExterno, IConsultaMensaje {

    private IDispatcher dispatcher;
    private SerializadorMensajes serializador;
    private IDirectorioPares directorio;
    private List<IReceptorMensaje> observadores;
    private int idLocal;
    private Mensaje mensajeRecibido;
    private final java.util.concurrent.atomic.AtomicInteger siguienteId = new java.util.concurrent.atomic.AtomicInteger(1);

    public Mensajeria(int idLocal, IDispatcher dispatcher,
            IDirectorioPares directorio, SerializadorMensajes serializador) {
        this.idLocal = idLocal;
        this.dispatcher = dispatcher;
        this.directorio = directorio;
        this.serializador = serializador;
        this.observadores = new ArrayList<>();
    }

    /**
     * empaqueta la partidaDTO en un mensaje, serelizandolo a bytes una sola vez
     * mandandolo por reda tdoso los jugadores registrados en el directorio
     *
     * @param partida
     */
    @Override
    public void enviar(PartidaDTO partida) {
        if (partida == null) {
            throw new IllegalArgumentException("La partida no puede ser nula.");
        }
        List<DireccionPar> destinos = resolverDestinos();
        Mensaje mensaje = new Mensaje(siguienteId.getAndIncrement(), idLocal, partida);
        byte[] datos;
        try {
            datos = serializador.serializar(mensaje);
        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo serializar el mensaje.", e);
        }

        for (DireccionPar destino : destinos) {
            dispatcher.enviar(datos, destino.ip(), destino.puerto());
        }
    }

    /**
     * suscribe un componente del mvc para avisarle cuando lleguen mensajes.
     *
     * @param observador
     */
    @Override
    public synchronized void attach(IReceptorMensaje observador) {
        if (observador == null) {
            throw new IllegalArgumentException("El observador no puede ser nulo.");
        }
        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    /**
     * Elimina un observador de la lista de notificaciones.
     */
    @Override
    public synchronized void detach(IReceptorMensaje observador) {
        observadores.remove(observador);
    }

    /**
     * se utiliza synchoronized para que, si llegan los paquetes seguidos no se
     * sobrescriba mensajeRecibido mientras se le ntofica a los observadores
     *
     * @param datos
     */
    @Override
    public synchronized void recibir(byte[] datos) {
        Mensaje mensaje;
        try {
            mensaje = serializador.deserializar(datos);
        } catch (IOException e) {
            System.err.println("Mensaje inválido: " + e.getMessage());
            return;
        }

        if (mensaje == null || mensaje.getIdRemitente() == idLocal) {
            return;
        }

        guardarRecibido(mensaje);
        notificar();
    }

    /**
     * Consulta al directorio las direcciones IP y puertos de todos los
     * jugadores excepto este nodo.
     */
    private List<DireccionPar> resolverDestinos() {
        return directorio.listarOtros(idLocal);
    }

    /**
     * avisamos a los observadores que hay un estado disponible hacemos una
     * copia de la lista para evitar errores por si un observador decide haacer
     * detach mientras se recorre el ciclo
     */
    private void notificar() {
        List<IReceptorMensaje> copia;
        synchronized (this) {
            copia = new ArrayList<>(observadores);
        }
        for (IReceptorMensaje observador : copia) {
            try {
                observador.update(this);
            } catch (RuntimeException e) {
                System.err.println("Error al notificar observador: " + e.getMessage());
            }
        }
    }

    @Override
    public int getRemitente() {
        return mensajeRecibido != null ? mensajeRecibido.getIdRemitente() : -1;
    }

    @Override
    public PartidaDTO getPartida() {
        return mensajeRecibido != null ? mensajeRecibido.getPartida() : null;
    }

    private void guardarRecibido(Mensaje mensaje) {
        this.mensajeRecibido = mensaje;
    }

    @Override
    public void enviar() {
        Mensaje mensaje = new Mensaje(siguienteId.getAndIncrement(), idLocal, null);
        byte[] datos;
        try {
            datos = serializador.serializar(mensaje);
        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo serializar el mensaje.", e);
        }
        for (DireccionPar destino : resolverDestinos()) {
            dispatcher.enviar(datos, destino.ip(), destino.puerto());
        }
        synchronized (this) {
            guardarRecibido(mensaje);
            notificar();
        }
    }
}
