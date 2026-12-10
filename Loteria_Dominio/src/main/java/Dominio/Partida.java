/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dominio;

import java.util.ArrayList;
import java.util.EnumMap;
import DTOS.EstadoPartida;
import DTOS.EstadoUnion;
import DTOS.JugadorDTO.Premio;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.Map;

/**
 * Mantiene los tableros, la baraja, el bonche y el ganador de cada método de victoria.
 * @author Diego
 */
class Partida {

    private final DTOS.ConfiguracionPartida configuracion;
    private final List<Jugador> jugadores;
    private final List<SolicitudIngreso> solicitudes = new ArrayList<>();
    private final int capacidadMaxima = 4;
    private EstadoPartida estado = EstadoPartida.EN_ESPERA;

    Partida(Jugador perfil, DTOS.ConfiguracionPartida ajustes, Baraja baraja) {
        this.jugadores = new ArrayList<>(List.of(perfil));
        this.configuracion = ajustes;
        this.baraja = baraja;
        this.aviso = "Sala abierta en espera de jugadores (1/" + capacidadMaxima + ").";
    }

    DTOS.ConfiguracionPartida getConfiguracion() { return configuracion; }

    private final Map<Premio, Jugador> metodosReclamados = new EnumMap<>(Premio.class);
    private final Baraja baraja;
    private final Bonche bonche = new Bonche();
    private boolean quedanCartasRemotas = true;
    private Carta cartaActual;
    private boolean finalizada;
    private String aviso = "Partida preparada. Esperando una carta.";

    public Partida(List<Jugador> jugadores, List<Tarjeta> tablas, Baraja baraja) {
        this.jugadores = new ArrayList<>();
        this.baraja = baraja;
        this.configuracion = DTOS.ConfiguracionPartida.PREDETERMINADA;
        prepararTablas(jugadores, tablas);
    }

    void prepararTablas(List<Jugador> jugadores, List<Tarjeta> tablas) {
        if (jugadores.size() < 2 || jugadores.size() > 4 || tablas.size() != jugadores.size()) {
            throw new IllegalArgumentException("Se necesitan entre 2 y 4 jugadores y una tabla para cada uno.");
        }

        Set<Integer> ids = new HashSet<>();
        for (int i = 0; i < jugadores.size(); i++) {
            int id = jugadores.get(i).getIdJugador();
            if (!ids.add(id)) {
                throw new IllegalArgumentException("Id de jugador repetido.");
            }
        }
        this.jugadores.clear();
        this.jugadores.addAll(jugadores);
        for (int i = 0; i < jugadores.size(); i++) {
            jugadores.get(i).asignarTarjeta(new TarjetaJugador(tablas.get(i), new boolean[16]));
        }
        this.estado = EstadoPartida.EN_CURSO;
    }

    /**
     * Integración CU3 → CU4: deja en la partida a los jugadores que confirmaron el inicio,
     * todavía sin tabla. Cada uno aparta la suya en el CU4 (Iniciar partida).
     */
    void prepararJugadores(List<Jugador> jugadores) {
        if (jugadores.size() < 2 || jugadores.size() > 4) {
            throw new IllegalArgumentException("Se necesitan entre 2 y 4 jugadores.");
        }
        Set<Integer> ids = new HashSet<>();
        for (Jugador jugador : jugadores) {
            if (!ids.add(jugador.getIdJugador())) {
                throw new IllegalArgumentException("Id de jugador repetido.");
            }
        }
        this.jugadores.clear();
        this.jugadores.addAll(jugadores);
        this.estado = EstadoPartida.EN_CURSO;
        setAviso("Seleccionando tarjetas.");
    }

    // --- Reglas de negocio de CU2: Solicitar unirse a partida ---

    EstadoPartida getEstadoPartida() {
        return estado;
    }

    private boolean admiteSolicitudes() {
        return estado == EstadoPartida.EN_ESPERA && !finalizada;
    }

    private boolean estaLlena() {
        return jugadores.size() >= capacidadMaxima;
    }

    private SolicitudIngreso buscarSolicitudPendiente(int idJugador) {
        for (SolicitudIngreso s : solicitudes) {
            if (s.isPendiente() && s.getSolicitante().getIdJugador() == idJugador) {
                return s;
            }
        }
        return null;
    }

    private void cancelarSolicitudesPendientes() {
        for (SolicitudIngreso s : solicitudes) {
            if (s.isPendiente()) {
                s.rechazar();
            }
        }
    }

    EstadoUnion registrarSolicitud(Jugador solicitante) {
        if (solicitante == null) {
            return EstadoUnion.RECHAZADA;
        }
        if (!admiteSolicitudes()) {
            return estaLlena() ? EstadoUnion.PARTIDA_LLENA : EstadoUnion.PARTIDA_INICIADA;
        }
        if (estaLlena()) {
            return EstadoUnion.PARTIDA_LLENA;
        }
        if (buscarJugador(solicitante.getIdJugador()) != null
                || buscarSolicitudPendiente(solicitante.getIdJugador()) != null) {
            return EstadoUnion.RECHAZADA;
        }
        solicitudes.add(new SolicitudIngreso(solicitante));
        setAviso("Nueva solicitud pendiente de " + solicitante.getNombre() + ".");
        return EstadoUnion.ESPERANDO;
    }

    EstadoUnion aprobarSolicitud(int idJugador) {
        if (!admiteSolicitudes()) {
            return estaLlena() ? EstadoUnion.PARTIDA_LLENA : EstadoUnion.PARTIDA_INICIADA;
        }
        if (estaLlena()) {
            return EstadoUnion.PARTIDA_LLENA;
        }
        SolicitudIngreso pendiente = buscarSolicitudPendiente(idJugador);
        if (pendiente == null) {
            return EstadoUnion.RECHAZADA;
        }
        pendiente.aprobar();
        Jugador admitido = pendiente.getSolicitante();
        if (buscarJugador(admitido.getIdJugador()) == null) {
            jugadores.add(admitido);
        }
        if (estaLlena()) {
            estado = EstadoPartida.LISTA_PARA_INICIAR;
            cancelarSolicitudesPendientes();
            setAviso(admitido.getNombre() + " fue aprobado. Partida completa (4/4): iniciando partida...");
        } else {
            setAviso(admitido.getNombre() + " fue aprobado (" + jugadores.size() + "/" + capacidadMaxima + ").");
        }
        return EstadoUnion.APROBADA;
    }

    EstadoUnion rechazarSolicitud(int idJugador) {
        SolicitudIngreso pendiente = buscarSolicitudPendiente(idJugador);
        if (pendiente == null) {
            return EstadoUnion.RECHAZADA;
        }
        pendiente.rechazar();
        setAviso("Solicitud de " + pendiente.getSolicitante().getNombre() + " rechazada.");
        return EstadoUnion.RECHAZADA;
    }

    List<Jugador> getSolicitudesPendientes() {
        List<Jugador> lista = new ArrayList<>();
        for (SolicitudIngreso s : solicitudes) {
            if (s.isPendiente()) {
                lista.add(s.getSolicitante());
            }
        }
        return lista;
    }

    void incorporarJugadoresSala(List<Jugador> remotos, String avisoRemoto) {
        for (Jugador remoto : remotos) {
            if (buscarJugador(remoto.getIdJugador()) == null && jugadores.size() < capacidadMaxima) {
                jugadores.add(remoto);
            }
        }
        if (estaLlena()) {
            estado = EstadoPartida.LISTA_PARA_INICIAR;
        }
        if (avisoRemoto != null && !avisoRemoto.isBlank()) {
            setAviso(avisoRemoto);
        }
    }

    public Partida(List<Jugador> jugadores, Baraja baraja) {
        if (jugadores.size() < 2 || jugadores.size() > 4) {
            throw new IllegalArgumentException("Se necesitan entre 2 y 4 jugadores.");
        }
        Set<Integer> ids = new HashSet<>();
        for (Jugador jugador : jugadores) {
            if (!ids.add(jugador.getIdJugador())) {
                throw new IllegalArgumentException("Id de jugador repetido.");
            }
        }
        this.jugadores = new ArrayList<Jugador>(jugadores);
        this.baraja = baraja;
        this.configuracion = DTOS.ConfiguracionPartida.PREDETERMINADA;
        this.aviso = "Seleccionando tarjetas.";
    }
//------------------------------------------------------------------------------
// CU4 - JOSMARA
//------------------------------------------------------------------------------
    // tarjetas que ya apartoalgun jugador
    public List<Tarjeta> getTarjetas() {
        List<Tarjeta> apartadas = new ArrayList<>();
        for (Jugador jugador : jugadores) {
            if (jugador.tieneTarjeta()) {
                apartadas.add(jugador.getTarjeta().getTarjeta());
            }
        }
        return apartadas;
    }

    //una tarjeta está ocupada si ya la tiene algún jugador
    public boolean isTarjetaOcupada(int numeroTabla) {
        for (Tarjeta tarjeta : getTarjetas()) {
            if (tarjeta.getNumeroTabla() == numeroTabla) {
                return true;
            }
        }
        return false;
    }

    //adjudica la tarjeta si esta libre y el jugador todavía no tiene una
    boolean apartarTarjeta(int idJugador, Tarjeta tarjeta) {
        Jugador jugador = buscarJugador(idJugador);
        if (jugador == null || tarjeta == null || jugador.tieneTarjeta()
                || isTarjetaOcupada(tarjeta.getNumeroTabla())) {
            return false;
        }
        TarjetaJugador tarjetaJugador = new TarjetaJugador(tarjeta);
        jugador.asignarTarjeta(tarjetaJugador);
        return true;
    }

    //la partida puede empezar cuando cada jugador tiene su tarjeta
    public boolean todosTienenTarjeta() {
        for (Jugador jugador : jugadores) {
            if (!jugador.tieneTarjeta()) {
                return false;
            }
        }
        return true;
    }

    //solo el anfitrión tiene baraja; los demás pares reciben las cartas por red
    public void barajar() {
        if (baraja != null) {
            baraja.barajar();
        }
    }
    
//------------------------------------------------------------------------------
//FIN CASO DE USO JOS
//------------------------------------------------------------------------------

    public List<Jugador> getJugadores() {
        return new ArrayList<Jugador>(jugadores);
    }

    public Jugador buscarJugador(int id) {
        for (Jugador j : jugadores) {
            if (j.getIdJugador() == id) {
                return j;
            }
        }
        return null;
    }

    public TarjetaJugador getTarjetaJugador(Jugador jugador) {
        return jugador.getTarjeta();
    }

    boolean hayCartas() {
        return baraja != null ? baraja.hayCartas() : quedanCartasRemotas;
    }

    public Bonche getBonche() {
        return bonche;
    }

    public Carta getCartaActual() {
        return cartaActual;
    }

    public boolean isFinalizada() {
        return finalizada;
    }

    public Jugador getGanador() {
        return getGanadorMetodo(Premio.BUENAS);
    }

    public String getAviso() {
        return aviso;
    }

    public void setAviso(String aviso) {
        this.aviso = aviso;
    }

    public Jugador getGanadorMetodo(Premio metodo) {
        return metodosReclamados.get(metodo);
    }

    // Un solo anfitrión canta: cada historial nuevo extiende al anterior.
    boolean incorporarCanto(List<Carta> historial, boolean quedanCartas) {
        List<Carta> conocidas = bonche.getCartasPasadas();
        if (baraja != null) {
            return conocidas.equals(historial);
        }
        int recibidas = conocidas.size();
        if (historial.size() < recibidas || !historial.subList(0, recibidas).equals(conocidas)) {
            return false;
        }
        for (Carta nueva : historial.subList(recibidas, historial.size())) {
            registrarCarta(nueva);
        }
        quedanCartasRemotas = quedanCartasRemotas && quedanCartas;
        return true;
    }

    private void registrarCarta(Carta carta) {
        if (carta == null || bonche.validaCarta(carta)) {
            return;
        }
        cartaActual = carta;
        bonche.registrarCartaGritada(carta);
    }

    private void registrarReclamacion(Jugador jugador, Premio metodo) {
        if (metodosReclamados.putIfAbsent(metodo, jugador) != null) {
            return;
        }
        jugador.sumarPuntos(Puntaje.porMetodo(metodo));
        if (metodo == Premio.BUENAS) {
            finalizada = true;
        }
    }

    public void cancelarPartida() {
        finalizada = true;
    }

    private boolean marcarCasilla(Jugador jugador, int posicion) throws CartaNoGritadaException {
        TarjetaJugador tabla = getTarjetaJugador(jugador);
        Carta carta = tabla.obtenerCarta(posicion);
        if (carta == null) {
            setAviso("Posición de casilla no válida.");
            return false;
        }
        if (!bonche.validaCarta(carta)) {
            throw new CartaNoGritadaException(jugador.getNombre() + ": esa carta todavía no ha sido gritada.");
        }
        if (!tabla.marcarCasilla(posicion)) {
            setAviso(jugador.getNombre() + ": esa casilla ya estaba marcada.");
            return false;
        }
        setAviso(jugador.getNombre() + " marcó " + carta.getNombre() + ".");
        return true;
    }

    void incorporarPremio(Jugador jugador, Premio metodo) {
        if (!configuracion.permite(metodo)) return;
        Jugador anterior = getGanadorMetodo(metodo);
        // Si dos pares aceptaron el mismo premio, gana el jugador con el id menor.
        if (anterior != null) {
            if (anterior.getIdJugador() <= jugador.getIdJugador()) {
                return;
            }
            anterior.sumarPuntos(-Puntaje.porMetodo(metodo));
            metodosReclamados.remove(metodo);
        }
        registrarReclamacion(jugador, metodo);
    }

    private Jugador jugadorValido(int idJugador) {
        Jugador j = buscarJugador(idJugador);
        return j != null && j.getTarjeta() != null && j.isActivo() ? j : null;
    }

    Carta jalarCarta() {
        if (baraja == null || jugadores.size() < 2 || isFinalizada()) {
            return null;
        }
        Carta carta = baraja.extraerCarta();
        if (carta != null) {
            registrarCarta(carta);
            setAviso("Carta gritada: " + carta.getNombre());
        }
        if (!baraja.hayCartas()) {
            cancelarPartida();
            setAviso("Se acabó el mazo.");
        }
        return carta;
    }

    boolean marcarCasilla(int idJugador, int posicion) throws CartaNoGritadaException {
        if (isFinalizada()) {
            return false;
        }
        Jugador j = jugadorValido(idJugador);
        if (j == null) {
            setAviso("Jugador no disponible.");
            return false;
        }
        return marcarCasilla(j, posicion);
    }

    boolean reclamarPremio(int idJugador, Premio metodo) {
        if (isFinalizada()) {
            return false;
        }
        Jugador j = jugadorValido(idJugador);
        if (j == null || metodo == null) {
            setAviso("Reclamación no válida.");
            return false;
        }
        if (!configuracion.permite(metodo)) {
            setAviso(metodo.nombre() + " está deshabilitado en esta partida.");
            return false;
        }
        Jugador anterior = getGanadorMetodo(metodo);
        if (anterior != null) {
            setAviso(metodo.nombre() + " ya fue reclamado por " + anterior.getNombre() + ".");
            return false;
        }
        boolean[] marcas = getTarjetaJugador(j).getEstadosCasillas();
        if (!cumplePatron(marcas, metodo)) {
            setAviso(j.getNombre() + ": todavía no completas " + metodo.nombre() + ".");
            return false;
        }
        registrarReclamacion(j, metodo);
        if (metodo == Premio.BUENAS) {
            setAviso(j.getNombre() + " consiguió Buenas. ¡Partida finalizada!");
        } else {
            setAviso(j.getNombre() + " consiguió " + metodo.nombre() + ": +"
                    + Puntaje.porMetodo(metodo) + " puntos.");
        }
        return true;
    }

    // Las posiciones van del 0 al 15, por filas. Cada método revisa una figura distinta en esa misma tabla.
    private boolean cumplePatron(boolean[] m, Premio metodo) {
        if (metodo == Premio.BUENAS) {
            for (boolean marcada : m) {
                if (!marcada) {
                    return false;
                }
            }
            return true;
        }
        if (metodo == Premio.CUATRO_ESQUINAS) {
            return m[0] && m[3] && m[12] && m[15];
        }
        if (metodo == Premio.CENTRO) {
            return m[5] && m[6] && m[9] && m[10];
        }
        for (int i = 0; i < 4; i++) {
            boolean fila = true;
            boolean columna = true;
            for (int k = 0; k < 4; k++) {
                fila = fila && m[i * 4 + k];
                columna = columna && m[k * 4 + i];
            }
            if (fila || columna) {
                return true;
            }
        }
        return (m[0] && m[5] && m[10] && m[15]) || (m[3] && m[6] && m[9] && m[12]);
    }

    boolean abandonarPartida(int idJugador) {
        if (isFinalizada()) {
            return false;
        }
        Jugador j = jugadorValido(idJugador);
        if (j == null) {
            return false;
        }
        j.abandonar();
        int activos = 0;
        for (Jugador item : getJugadores()) {
            if (item.isActivo()) {
                activos++;
            }
        }
        setAviso(j.getNombre() + " abandonó la partida.");
        if (activos < 2) {
            cancelarPartida();
            setAviso("Partida cancelada: quedan menos de dos jugadores.");
        }
        return true;
    }
}
