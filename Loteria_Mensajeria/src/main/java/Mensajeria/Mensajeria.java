package Mensajeria;

import Comunicacion.IDispatcher;
import Comunicacion.IReceptorExterno;
import DTOS.*;
import Directorio.DireccionPar;
import Directorio.IDirectorioPares;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Serializa las fotos para los demás pares y notifica a los observadores de cada sobre recibido. */
public class Mensajeria implements ISalidaRegistro, IMensajeria, IReceptorExterno, IConsultaMensaje {

    private IDispatcher dispatcher;
    private SerializadorMensajes serializador;
    private IDirectorioPares directorio;
    private List<IReceptorMensaje> observadores;
    private volatile int idLocal;
    private volatile DireccionPar propia;
    private volatile int solicitudPendiente;

    public Mensajeria(DireccionPar propia, IDispatcher dispatcher, IDirectorioPares directorio,
            SerializadorMensajes serializador) {
        this(propia.idPar(), dispatcher, directorio, serializador);
        this.propia = propia;
    }

    private boolean registroSolicitado;

    @Override public void solicitarRegistro(String nombre, JugadorDTO.Avatar avatar) {
        registroSolicitado = true;
        enviar(new PeticionRegistroDTO(PeticionRegistroDTO.Operacion.RESERVAR, propia, null, avatar, nombre));
    }

    @Override public void confirmarIdRegistro(int id) {
        propia = new DireccionPar(id, propia.ip(), propia.puerto());
        idLocal = id;
    }

    @Override public void publicarPartida(ConfiguracionPartida ajustes) {
        enviar(new PeticionRegistroDTO(PeticionRegistroDTO.Operacion.PUBLICAR, propia, ajustes, null, null));
    }

    public void salirDelRegistro() {
        if (registroSolicitado) {
            enviarAlDirectorio(new PeticionRegistroDTO(PeticionRegistroDTO.Operacion.SALIR, propia, null, null, null),
                    (id, motivo) -> System.err.println("No se pudo comunicar la salida al Directorio: " + motivo));
        }
    }

    public int getIdLocal() { return idLocal; }

    public void consultarSesionDemo(Consumer<String> alFallar) {
        var peticion = new PeticionRegistroDTO(PeticionRegistroDTO.Operacion.PREPARAR_DEMO, propia, null, null, null);
        enviarAlDirectorio(peticion, (id, motivo) -> alFallar.accept(motivo));
    }

    @Override public SesionDemoDTO getSesionDemo() {
        return mensajeRecibido != null && mensajeRecibido.getContenido() instanceof SesionDemoDTO s ? s : null;
    }

    @Override public void enviar(PeticionRegistroDTO peticion) {
        enviarAlDirectorio(peticion, this::notificarFalloRegistro);
    }

    @Override public boolean esSolicitudPendiente(int id) {
        return id == solicitudPendiente;
    }

    private void enviarAlDirectorio(PeticionRegistroDTO peticion, java.util.function.BiConsumer<Integer, String> alFallar) {
        DireccionPar central = directorio.getServidor();
        if (central == null || propia == null) {
            throw new IllegalStateException("Falta la dirección del jugador o del Directorio central.");
        }
        if (peticion == null || peticion.operacion() == null || !propia.equals(peticion.origen())) {
            throw new IllegalArgumentException("Se requiere una petición del par local.");
        }
        Mensaje sobre = crearSobre(peticion);
        int id = sobre.getId();
        solicitudPendiente = id;
        enviar(sobre, List.of(central), motivo -> alFallar.accept(id, motivo));
    }

    @Override public RespuestaRegistroDTO getRespuestaRegistro() {
        return mensajeRecibido != null && mensajeRecibido.getContenido() instanceof RespuestaRegistroDTO r ? r : null;
    }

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
        enviar(crearSobre(partida), resolverDestinos(), System.err::println);
    }

    private Mensaje crearSobre(IContenidoMensaje contenido) {
        return new Mensaje(siguienteId.getAndIncrement(), idLocal, contenido);
    }

    private void enviar(Mensaje mensaje, List<DireccionPar> destinos, Consumer<String> alFallar) {
        byte[] datos;
        try {
            datos = serializador.serializar(mensaje);
        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo serializar el mensaje.", e);
        }

        for (DireccionPar destino : destinos) {
            dispatcher.enviarConAviso(datos, destino.ip(), destino.puerto(), alFallar);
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

        boolean central = mensaje.getIdRemitente() == 0;
        if (central) {
            if (mensaje.getId() != solicitudPendiente) return;
            if (!(mensaje.getContenido() instanceof RespuestaRegistroDTO)
                    && !(mensaje.getContenido() instanceof SesionDemoDTO)) {
                return;
            }
        } else if (mensaje.getPartida() == null) {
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
        notificar(observador -> observador.update(this));
    }

    private void notificarFalloRegistro(int id, String motivo) {
        notificar(observador -> observador.falloEnvioRegistro(id, motivo));
    }

    private void notificar(Consumer<IReceptorMensaje> aviso) {
        List<IReceptorMensaje> copia;
        synchronized (this) {
            copia = new ArrayList<>(observadores);
        }
        for (IReceptorMensaje observador : copia) {
            try {
                aviso.accept(observador);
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
