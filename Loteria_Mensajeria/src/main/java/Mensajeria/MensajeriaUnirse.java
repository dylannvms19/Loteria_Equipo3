package Mensajeria;

import Comunicacion.IDispatcher;
import Comunicacion.IReceptorExterno;
import DTOS.AvisoIngreso;
import DTOS.EstadoUnion;
import DTOS.JugadorDTO;
import DTOS.PartidaDTO;
import DTOS.RespuestaUnirse;
import DTOS.SolicitudUnirse;
import Directorio.DireccionPar;
import Directorio.IDirectorioPares;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mensajería P2P para CU2 (Solicitar unirse a partida).
 * Resuelve direcciones en IDirectorioPares, serializa con ProtocoloUnirse,
 * despacha por IDispatcher y notifica llegadas a un único contrato IReceptorUnirse.
 */
public class MensajeriaUnirse implements ISalidaUnirse, IConsultaUnirse, IReceptorExterno {

    public static final int ID_ANFITRION = 1;

    private final int idLocal;
    private final int idAnfitrion;
    private final DireccionPar propia;
    private final IDispatcher dispatcher;
    private final IDirectorioPares directorio;
    private final ProtocoloUnirse protocolo;
    private final List<IReceptorUnirse> observadores = new ArrayList<>();
    private final Map<Integer, DireccionPar> pendientes = new HashMap<>();

    private TipoMensajeUnirse tipoActual;
    private Object mensajeActual;

    public MensajeriaUnirse(DireccionPar propia, IDispatcher dispatcher,
            IDirectorioPares directorio, ProtocoloUnirse protocolo) {
        this(propia, ID_ANFITRION, dispatcher, directorio, protocolo);
    }

    public MensajeriaUnirse(DireccionPar propia, int idAnfitrion, IDispatcher dispatcher,
            IDirectorioPares directorio, ProtocoloUnirse protocolo) {
        if (propia == null || dispatcher == null || directorio == null || protocolo == null) {
            throw new IllegalArgumentException("Faltan dependencias para MensajeriaUnirse.");
        }
        this.idLocal = propia.idPar();
        this.idAnfitrion = idAnfitrion > 0 ? idAnfitrion : ID_ANFITRION;
        this.propia = propia;
        this.dispatcher = dispatcher;
        this.directorio = directorio;
        this.protocolo = protocolo;
    }

    @Override
    public void solicitarUnirse(JugadorDTO solicitante) {
        DireccionPar anfitrion = directorio.buscar(idAnfitrion);
        if (anfitrion == null) {
            throw new IllegalStateException("No se encontró la dirección del anfitrión en el directorio local.");
        }
        byte[] datos = protocolo.codificarSolicitud(new SolicitudUnirse(solicitante, propia));
        enviarA(anfitrion, datos);
    }

    @Override
    public synchronized void responderSolicitud(int idDestino, EstadoUnion estado, PartidaDTO partida, String aviso) {
        DireccionPar destino = pendientes.remove(idDestino);
        if (destino == null) {
            destino = directorio.buscar(idDestino);
        }
        if (destino == null) {
            return;
        }
        List<DireccionPar> paresAdmitidos = List.of();
        if (estado == EstadoUnion.APROBADA) {
            directorio.agregar(destino);
            List<DireccionPar> lista = new ArrayList<>(directorio.listarOtros(idDestino));
            lista.add(propia);
            paresAdmitidos = lista;
        }
        RespuestaUnirse respuesta = new RespuestaUnirse(estado, aviso, partida, paresAdmitidos);
        byte[] datos = protocolo.codificarRespuesta(respuesta);
        enviarA(destino, datos);
    }

    @Override
    public synchronized void anunciarIngreso(JugadorDTO nuevoJugador, PartidaDTO partida) {
        if (nuevoJugador == null) {
            return;
        }
        DireccionPar nuevoPar = directorio.buscar(nuevoJugador.getId());
        AvisoIngreso aviso = new AvisoIngreso(nuevoJugador, nuevoPar, partida);
        byte[] datos = protocolo.codificarAviso(aviso);
        for (DireccionPar par : directorio.listarOtros(idLocal)) {
            if (par.idPar() != nuevoJugador.getId()) {
                enviarA(par, datos);
            }
        }
    }

    @Override
    public synchronized void recibir(byte[] datos) {
        if (!protocolo.esMensajeUnirse(datos)) {
            return;
        }
        TipoMensajeUnirse tipo;
        Object mensaje;
        try {
            tipo = protocolo.leerTipo(datos);
            switch (tipo) {
                case SOLICITUD -> {
                    SolicitudUnirse sol = protocolo.leerSolicitud(datos);
                    if (sol.getSolicitante() != null && sol.getOrigen() != null) {
                        pendientes.put(sol.getSolicitante().getId(), sol.getOrigen());
                    }
                    mensaje = sol;
                }
                case RESPUESTA -> {
                    RespuestaUnirse resp = protocolo.leerRespuesta(datos);
                    if (resp.getEstado() == EstadoUnion.APROBADA) {
                        for (DireccionPar par : resp.getParesAdmitidos()) {
                            if (par != null && par.idPar() != idLocal) {
                                directorio.agregar(par);
                            }
                        }
                    }
                    mensaje = resp;
                }
                case AVISO_INGRESO -> {
                    AvisoIngreso aviso = protocolo.leerAviso(datos);
                    if (aviso.getNuevoPar() != null && aviso.getNuevoPar().idPar() != idLocal) {
                        directorio.agregar(aviso.getNuevoPar());
                    }
                    mensaje = aviso;
                }
                default -> {
                    return;
                }
            }
        } catch (RuntimeException e) {
            System.err.println("Mensaje de unión inválido: " + e.getMessage());
            return;
        }
        this.tipoActual = tipo;
        this.mensajeActual = mensaje;
        notificar();
    }

    @Override
    public synchronized void attach(IReceptorUnirse observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    @Override
    public synchronized void detach(IReceptorUnirse observador) {
        observadores.remove(observador);
    }

    private void notificar() {
        List<IReceptorUnirse> copia;
        synchronized (this) {
            copia = new ArrayList<>(observadores);
        }
        for (IReceptorUnirse obs : copia) {
            obs.update(this);
        }
    }

    private void enviarA(DireccionPar destino, byte[] datos) {
        dispatcher.enviar(datos, destino.ip(), destino.puerto());
    }

    @Override
    public synchronized TipoMensajeUnirse getTipo() {
        return tipoActual;
    }

    @Override
    public synchronized SolicitudUnirse getSolicitud() {
        return mensajeActual instanceof SolicitudUnirse s ? s : null;
    }

    @Override
    public synchronized RespuestaUnirse getRespuesta() {
        return mensajeActual instanceof RespuestaUnirse r ? r : null;
    }

    @Override
    public synchronized AvisoIngreso getAvisoIngreso() {
        return mensajeActual instanceof AvisoIngreso a ? a : null;
    }
}
