package Mensajeria;

import Directorio.DirectorioPares;
import Directorio.IDirectorioPares;
import Directorio.DireccionPar;
import Comunicacion.IDispatcher;
import Comunicacion.IReceptorExterno;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Selecciona destinatarios, serializa y entrega mensajes interpretados.
 */
public class Mensajeria implements IMensajeria, IReceptorExterno {

    private final DireccionPar propia;
    private final IDispatcher dispatcher;
    private final IDirectorioPares directorio;
    private final SerializadorMensajes serializador;
    // Lista de observadores, no Map de observadores.
    private final List<IReceptorMensaje> observadores = new ArrayList<IReceptorMensaje>();
    private final Map<Integer, Long> ultimaSecuencia = new HashMap<Integer, Long>();
    private final AtomicLong secuencia = new AtomicLong(System.currentTimeMillis());
    private final Object candadoConsulta = new Object();
    private final BlockingQueue<Mensaje> respuestas = new LinkedBlockingQueue<Mensaje>();
    private volatile long consultaPendiente = -1;

    public Mensajeria(DireccionPar propia, IDispatcher dispatcher,
            IDirectorioPares directorio, SerializadorMensajes serializador) {
        this.propia = propia;
        this.dispatcher = dispatcher;
        this.directorio = directorio;
        this.serializador = serializador;
    }

    public void setServidorCentral(DireccionPar servidorCentral) {
        directorio.setServidor(servidorCentral);
    }

    @Override
    public synchronized void attach(IReceptorMensaje receptor) {
        if (receptor == null) {
            throw new IllegalArgumentException("Receptor nulo.");
        }
        if (!observadores.contains(receptor)) {
            observadores.add(receptor);
        }
    }

    @Override
    public synchronized void detach(IReceptorMensaje receptor) {
        observadores.remove(receptor);
    }

    @Override
    public void enviarMensaje(TipoMensaje tipo, String... argumentos) {
        if (tipo.esDeDirectorio()) {
            throw new IllegalArgumentException("Use registrarEnServidor o consultarPares.");
        }
        Mensaje mensaje = nuevoMensaje(tipo, argumentos);
        enviar(mensaje, DestinoLogico.otrosPares());
    }

    @Override
    public void enviarAJugador(int id, TipoMensaje tipo, String... argumentos) {
        enviar(nuevoMensaje(tipo, argumentos), DestinoLogico.jugador(id));
    }

    @Override
    public void enviar(Mensaje mensaje, DestinoLogico destino) {
        if (mensaje == null || destino == null) {
            throw new IllegalArgumentException("Mensaje y destino son obligatorios.");
        }
        for (DireccionPar direccion : resolverDestinos(destino)) {
            enviarA(mensaje, direccion);
        }
    }

    private List<DireccionPar> resolverDestinos(DestinoLogico destino) {
        if (destino.getAlcance().equals("OTROS_PARES")) {
            return directorio.listarOtros(propia.idPar());
        }
        DireccionPar direccion;
        if (destino.getAlcance().equals("SERVIDOR")) {
            direccion = directorio.getServidor();
            if (direccion == null) {
                throw new IllegalStateException("No se configuró el servidor central.");
            }
        } else {
            if (destino.getIdPar() == propia.idPar()) {
                throw new IllegalArgumentException("El destinatario debe ser otro jugador.");
            }
            direccion = directorio.buscar(destino.getIdPar());
            if (direccion == null) {
                throw new IllegalStateException("No se conoce la dirección del jugador " + destino.getIdPar());
            }
        }
        return Arrays.asList(direccion);
    }

    private Mensaje nuevoMensaje(TipoMensaje tipo, String... argumentos) {
        return new Mensaje(tipo, propia.idPar(), secuencia.incrementAndGet(), Arrays.asList(argumentos));
    }

    private void enviarA(Mensaje mensaje, DireccionPar destino) {
        try {
            byte[] datos = serializador.serializar(mensaje);
            dispatcher.enviar(datos, destino.ip(), destino.puerto());
        } catch (IOException e) {
            throw new IllegalArgumentException("No se puede serializar el mensaje.", e);
        }
    }

    @Override
    public void recibir(byte[] datos) {
        Mensaje mensaje;
        try {
            mensaje = serializador.deserializar(datos);
        } catch (IOException e) {
            System.err.println("Mensaje inválido: " + e.getMessage());
            return;
        }
        if (mensaje.getTipo() == TipoMensaje.RESPUESTA_PARES) {
            DireccionPar central = directorio.getServidor();
            if (central != null && mensaje.getIdOrigen() == central.idPar()
                    && mensaje.getSecuencia() == consultaPendiente) {
                respuestas.offer(mensaje);
            }
            return;
        }
        if (mensaje.getIdOrigen() == propia.idPar()) {
            return;
        }
        // La deduplicación se aplica a eventos de juego, no a consultas del directorio.
        if (!mensaje.getTipo().esDeDirectorio()) {
            synchronized (ultimaSecuencia) {
                Long ultima = ultimaSecuencia.get(mensaje.getIdOrigen());
                if (ultima != null && mensaje.getSecuencia() <= ultima) {
                    return;
                }
                ultimaSecuencia.put(mensaje.getIdOrigen(), mensaje.getSecuencia());
            }
        }
        notificar(mensaje);
    }

    private void notificar(Mensaje mensaje) {
        List<IReceptorMensaje> copia;
        synchronized (this) {
            copia = new ArrayList<IReceptorMensaje>(observadores);
        }
        for (IReceptorMensaje receptor : copia) {
            try {
                if (receptor.acepta(mensaje.getTipo().name())) {
                    receptor.update(mensaje);
                }
            } catch (RuntimeException e) {
                System.err.println("Receptor de mensajes: " + e.getMessage());
            }
        }
    }

    @Override
    public List<DireccionPar> registrarEnServidor() throws IOException {
        return consultar(nuevoMensaje(TipoMensaje.REGISTRAR_PAR,
                String.valueOf(propia.idPar()), propia.ip(), String.valueOf(propia.puerto())));
    }

    @Override
    public List<DireccionPar> consultarPares() throws IOException {
        return consultar(nuevoMensaje(TipoMensaje.CONSULTAR_PARES));
    }

    /**
     * Bloquea hasta 5 segundos. No llamar desde el hilo Swing ni desde
     * update().
     */
    private List<DireccionPar> consultar(Mensaje solicitud) throws IOException {
        synchronized (candadoConsulta) {
            DireccionPar central = directorio.getServidor();
            if (central == null) {
                throw new IOException("No se configuró el servidor central.");
            }
            respuestas.clear();
            consultaPendiente = solicitud.getSecuencia();
            try {
                enviar(solicitud, DestinoLogico.servidor());
                Mensaje respuesta = respuestas.poll(5, TimeUnit.SECONDS);
                if (respuesta == null) {
                    throw new IOException("El directorio no respondió a tiempo.");
                }
                List<DireccionPar> pares = DirectorioPares.parsearLista(respuesta.getArgumento(0));
                directorio.reemplazar(pares);
                return directorio.listarOtros(propia.idPar());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("Consulta interrumpida.", e);
            } catch (IllegalArgumentException | IllegalStateException e) {
                throw new IOException("No se pudo consultar el directorio.", e);
            } finally {
                consultaPendiente = -1;
                respuestas.clear();
            }
        }
    }

    /**
     * Utilizada por el servicio de directorio del servidor central.
     */
    public void responderDirectorio(Mensaje solicitud, DireccionPar destino, String lista) {
        Mensaje respuesta = new Mensaje(TipoMensaje.RESPUESTA_PARES, propia.idPar(),
                solicitud.getSecuencia(), Arrays.asList(lista));
        enviarA(respuesta, destino);
    }

    @Override
    public int getIdNodo() {
        return propia.idPar();
    }
}
