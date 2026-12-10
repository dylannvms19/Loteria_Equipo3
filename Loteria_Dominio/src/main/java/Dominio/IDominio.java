package Dominio;

import DTOS.CartaDTO;
import DTOS.EstadoUnion;
import DTOS.JugadorDTO;
import DTOS.JugadorDTO.Premio;
import DTOS.PartidaDTO;
import DTOS.TarjetaDTO;
import java.util.List;

public interface IDominio {
    record Participante(int id, String nombre, DTOS.JugadorDTO.Avatar avatar) {
        public Participante(int id, String nombre) { this(id, nombre, null); }
    }

    static IDominio crear(List<Participante> participantes) {
        return crear(participantes, false);
    }

    static IDominio crear(List<Participante> participantes, boolean anfitrion) {
        List<Jugador> jugadores = participantes.stream()
                .map(p -> p.avatar() == null ? new Jugador(p.id(), p.nombre(), 0)
                        : Jugador.registrar(p.id(), p.nombre(), p.avatar().name())).toList();
        return new FachadaDominio(jugadores, anfitrion, new java.util.Random());
    }

    static IDominio paraRegistro(int idLocal) {
        return new FachadaDominio(idLocal);
    }

    void registrarJugador(String nombre, String avatar);
    void confirmarIdRegistro(int id);
    void crearPartida(DTOS.ConfiguracionPartida ajustes);
    void prepararDemo(List<Participante> participantes, int idAnfitrion, DTOS.ConfiguracionPartida ajustes);
    /** Integración CU3 → CU4: jugadores de la partida sin tablas, para que cada uno escoja la suya. */
    void prepararJugadores(List<Participante> participantes, int idAnfitrion, DTOS.ConfiguracionPartida ajustes);
    void incorporarPerfilesDemo(PartidaDTO foto);
    EstadoUnion registrarSolicitud(JugadorDTO solicitante);
    EstadoUnion aprobarSolicitud(int idJugador);
    EstadoUnion rechazarSolicitud(int idJugador);
    List<JugadorDTO> getSolicitudesPendientes();
    /**
     * CU4 (Iniciar partida): crea el dominio sin tablas asignadas para que cada
     * jugador escoja la suya. Solo el anfitrión tiene baraja, y queda sin barajar
     * hasta que todos tienen tarjeta.
     */
    static IDominio crearParaSeleccion(List<Participante> participantes, boolean anfitrion) {
        List<Jugador> jugadores = participantes.stream()
                .map(p -> new Jugador(p.id(), p.nombre(), 0)).toList();
        return new FachadaDominio(jugadores, anfitrion, new java.util.Random(), true);
    }

    CartaDTO jalarCarta();
    boolean marcarCasilla(int idJugador, int posicion) throws CartaNoGritadaException;
    boolean reclamarPremio(int idJugador, Premio metodo);
    boolean abandonarPartida(int idJugador);
    boolean isFinalizada();
    PartidaDTO getEstado();
    void incorporarEstadoRemoto(PartidaDTO foto);

    // ---- CU4: Iniciar partida ----
    List<TarjetaDTO> getTarjetasDisponibles();
    boolean apartarTarjeta(int idJugador, int idTarjeta);
    boolean todosTienenTarjeta();
    void barajar();
}
