
package Directorio;

import DTOS.*;
import DTOS.JugadorDTO.Avatar;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Directorio de pares: quién está en la red y dónde escucha. Lo usan los dos lados del diagrama:
 * el Par (guarda lo que le responde el servidor) y el Servidor central (guarda los registros).
 * Es seguro entre hilos.
 *
 * @author Dylan
 */
public class DirectorioPares implements IDirectorioPares {
    private final Map<Integer, DireccionPar> pares = new java.util.LinkedHashMap<>();
    private DireccionPar servidor;
    private DireccionPar anfitrionReservado;
    private ConfiguracionPartida publicada;
    private final Map<DireccionPar, DireccionPar> registros = new HashMap<>();
    private final Map<DireccionPar, SesionDemoDTO.Asiento> perfiles = new java.util.LinkedHashMap<>();
    private List<SesionDemoDTO.Asiento> sesionDemo = List.of();

    @Override
    public synchronized RespuestaRegistroDTO reservarAnfitrion(DireccionPar origen, String nombre, Avatar avatar) {
        if (origen.idPar() <= 0) {
            return respuesta(origen, EstadoRegistro.ERROR, "El id del jugador debe ser positivo.");
        }
        if (nombre == null || nombre.isBlank()) {
            return respuesta(origen, EstadoRegistro.ERROR, "Escribe el nombre del jugador.");
        }
        if (avatar == null) {
            return respuesta(origen, EstadoRegistro.ERROR, "Elige uno de los cuatro avatares.");
        }
        // Una reserva repetida (incluso tras perder la primera respuesta) recupera el mismo id.
        DireccionPar registrada = registros.get(origen);
        if (registrada == null) {
            if (perfiles.values().stream().anyMatch(asiento -> asiento.avatar() == avatar)) {
                String aviso = perfiles.size() == Avatar.values().length
                        ? "Todos los avatares están ocupados en esta partida."
                        : "Ese avatar ya está ocupado. Elige otro.";
                return respuesta(origen, EstadoRegistro.ERROR, aviso);
            }
            int id = origen.idPar();
            while (pares.containsKey(id)) {
                id = id == Integer.MAX_VALUE ? 1 : id + 1;
            }
            registrada = new DireccionPar(id, origen.ip(), origen.puerto());
            agregar(registrada);
            registros.put(origen, registrada);
            registros.put(registrada, registrada);
            perfiles.put(registrada, new SesionDemoDTO.Asiento(registrada, nombre.strip(), avatar));
        } else if (!new SesionDemoDTO.Asiento(registrada, nombre.strip(), avatar).equals(perfiles.get(registrada))) {
            return respuesta(origen, EstadoRegistro.ERROR, "Usa el nombre y el avatar de tu registro para reintentar.");
        }
        origen = registrada;
        if (anfitrionReservado == null) {
            anfitrionReservado = origen;
        }
        if (anfitrionReservado.equals(origen)) {
            return publicada == null
                    ? respuesta(origen, EstadoRegistro.ANFITRION, "Eres el anfitrión. Configura la partida.")
                    : respuesta(origen, EstadoRegistro.PUBLICADA, "Tu partida está publicada.");
        }
        return publicada == null
                ? respuesta(origen, EstadoRegistro.EN_PREPARACION, "El anfitrión está configurando la partida.")
                : respuesta(origen, EstadoRegistro.DISPONIBLE, "Hay una partida disponible para solicitar ingreso.");
    }

    @Override
    public synchronized RespuestaRegistroDTO confirmarPublicacion(DireccionPar origen, ConfiguracionPartida ajustes) {
        if (!origen.equals(anfitrionReservado) || !registros.containsKey(origen) || ajustes == null) {
            return respuesta(origen, EstadoRegistro.ERROR, "Solo el anfitrión puede publicar una partida configurada.");
        }
        if (publicada != null && !publicada.equals(ajustes)) {
            return respuesta(origen, EstadoRegistro.ERROR, "La partida ya se publicó con otros ajustes.");
        }
        publicada = ajustes;
        String aviso = pares.size() < 2
                ? "Tu partida está publicada. Esperando a otro jugador registrado."
                : "Tu partida está publicada.";
        return respuesta(origen, EstadoRegistro.PUBLICADA, aviso);
    }

    private RespuestaRegistroDTO respuesta(DireccionPar origen, EstadoRegistro estado, String aviso) {
        return new RespuestaRegistroDTO(estado, anfitrionReservado, publicada, aviso, origen.idPar());
    }

    @Override
    public synchronized SesionDemoDTO prepararDemo(DireccionPar origen) {
        if (publicada == null || !origen.equals(pares.get(origen.idPar()))) {
            return new SesionDemoDTO(List.of(), "Se requiere un registro válido y una partida publicada.");
        }
        if (sesionDemo.isEmpty() && !registros.containsKey(anfitrionReservado)) {
            return new SesionDemoDTO(List.of(), "El anfitrión salió de la sesión.");
        }
        if (sesionDemo.isEmpty() && pares.size() < 2) {
            return new SesionDemoDTO(List.of(), "Esperando a otro jugador registrado. Vuelve a pulsar Continuar a jugar (demo).");
        }
        if (sesionDemo.isEmpty()) {
            // Orden de registro: el anfitrión y hasta tres invitados.
            sesionDemo = List.copyOf(perfiles.values());
        }
        if (sesionDemo.stream().noneMatch(asiento -> asiento.direccion().equals(origen))) {
            return new SesionDemoDTO(List.of(), "La demo ya tiene su grupo de jugadores.");
        }
        return new SesionDemoDTO(sesionDemo, "");
    }

    @Override
    public synchronized void salir(DireccionPar origen) {
        DireccionPar registrada = registros.get(origen);
        if (registrada == null) return;
        registros.values().removeIf(registrada::equals);
        perfiles.remove(registrada);
        pares.remove(registrada.idPar());
        if (registros.isEmpty()) {
            anfitrionReservado = null;
            publicada = null;
            sesionDemo = List.of();
        }
    }

    @Override
    public synchronized DireccionPar buscar(int idPar) {
        return pares.get(idPar);
    }

    @Override
    public synchronized List<DireccionPar> listarOtros(int idLocal) {
        List<DireccionPar> otros = new ArrayList<DireccionPar>();
        for (DireccionPar par : pares.values()) {
            if (par.idPar() != idLocal
                    && (servidor == null || par.idPar() != servidor.idPar())) {
                otros.add(par);
            }
        }
        return otros;
    }

    @Override
    public synchronized DireccionPar getServidor() { return servidor; }

    @Override
    public synchronized void setServidor(DireccionPar servidor) { this.servidor = servidor; }

    /** @return true si el id era nuevo (si ya existía, se actualiza su dirección). */
    public synchronized boolean agregar(DireccionPar par) {
        return pares.put(par.idPar(), par) == null;
    }

    public synchronized void quitar(int idPeer) {
        pares.remove(idPeer);
    }

    /** Sustituye todo el contenido por la lista dada. */
    public synchronized void reemplazar(Collection<DireccionPar> nuevos) {
        pares.clear();
        for (DireccionPar p : nuevos) {
            pares.put(p.idPar(), p);
        }
    }

    /** Copia ordenada por id. */
    public synchronized List<DireccionPar> obtener() {
        List<DireccionPar> copia = new ArrayList<>(pares.values());
        copia.sort(java.util.Comparator.comparingInt(DireccionPar::idPar));
        return copia;
    }

    public synchronized int tamano() {
        return pares.size();
    }

    /** Formato de cable de la lista: {@code 1@host:6001;2@host:6002} (vacío si no hay pares). */
    public String serializar() {
        StringBuilder sb = new StringBuilder();
        for (DireccionPar p : obtener()) {
            if (sb.length() > 0) {
                sb.append(';');
            }
            sb.append(p.idPar()).append('@').append(p.ip()).append(':').append(p.puerto());
        }
        return sb.toString();
    }

    /** Inversa de {@link #serializar()}. Lanza IllegalArgumentException si algún elemento es inválido. */
    public static List<DireccionPar> parsearLista(String texto) {
        List<DireccionPar> lista = new ArrayList<DireccionPar>();
        if (texto == null || texto.isBlank()) {
            return lista;
        }
        for (String elemento : texto.split(";")) {
            lista.add(DireccionPar.parsear(elemento));
        }
        return lista;
    }
}
