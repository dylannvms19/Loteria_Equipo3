package Dominio;

import java.util.ArrayList;
import java.util.Set;
import java.util.List;
import java.util.Random;
import java.util.EnumSet;
import DTOS.CartaDTO;
import DTOS.EstadoUnion;
import DTOS.JugadorDTO;
import DTOS.JugadorDTO.Premio;
import DTOS.PartidaDTO;

/**
 * Esta es la entrada del MVC a las reglas del juego. También arma la foto
 * pública e incorpora la que llega del otro par
 *
 * @author ori
 */
class FachadaDominio implements IDominio, IDominioSalaEspera {

    private final List<Carta> catalogo = crearCatalogo();
    private Partida partida;
    private int idLocal;
    private Jugador perfilLocal;

    FachadaDominio(int idLocal) {
        if (idLocal <= 0) {
            throw new IllegalArgumentException("El id del jugador debe ser positivo.");
        }
        this.idLocal = idLocal;
    }

    @Override
    public synchronized void registrarJugador(String nombre, String avatar) {
        if (existePartidaLocal()) {
            throw new IllegalStateException("Ya existe una partida local.");
        }
        perfilLocal = Jugador.registrar(idLocal, nombre, avatar);
    }

    @Override
    public synchronized void confirmarIdRegistro(int id) {
        if (id == idLocal) {
            return;
        }
        if (id <= 0 || perfilLocal == null || existePartidaLocal()) {
            throw new IllegalStateException("No se puede cambiar la identidad de la partida.");
        }
        perfilLocal = Jugador.registrar(id, perfilLocal.getNombre(), perfilLocal.getAvatar());
        idLocal = id;
    }

    private boolean existePartidaLocal() {
        return partida != null;
    }

    @Override
    public synchronized void crearPartida(DTOS.ConfiguracionPartida ajustes) {
        if (perfilLocal == null || ajustes == null) {
            throw new IllegalArgumentException("Se requieren un perfil registrado y ambos ajustes.");
        }
        if (existePartidaLocal()) {
            throw new IllegalStateException("Ya existe una partida local.");
        }
        partida = new Partida(perfilLocal, ajustes, new Baraja(catalogo, new Random()));
    }

    @Override
    public synchronized void prepararDemo(List<Participante> participantes, int idAnfitrion, DTOS.ConfiguracionPartida ajustes) {
        var ids = participantes.stream().map(Participante::id).toList();
        if (perfilLocal == null || ajustes == null || ids.size() < 2 || ids.size() > 4
                || !ids.contains(idLocal) || !ids.contains(idAnfitrion) || Set.copyOf(ids).size() != ids.size()) {
            throw new IllegalArgumentException("La demo requiere de dos a cuatro participantes distintos.");
        }
        if (perfilLocal.getTarjeta() != null) {
            throw new IllegalStateException("La partida ya tiene tablas preparadas.");
        }
        if (idAnfitrion == idLocal && !existePartidaLocal()) {
            throw new IllegalStateException("El anfitrión debe haber creado la partida antes de iniciarla.");
        }
        List<Jugador> jugadores = participantes.stream().sorted(java.util.Comparator.comparingInt(Participante::id))
                .map(p -> p.id() == idLocal ? perfilLocal : Jugador.registrar(p.id(), p.nombre(), p.avatar().name()))
                .toList();
        if (partida == null) {
            partida = new Partida(perfilLocal, ajustes, null);
        } else if (!partida.getConfiguracion().equals(ajustes)) {
            throw new IllegalStateException("Los ajustes publicados difieren de los de la partida.");
        }
        partida.prepararTablas(jugadores, new CatalogoTarjetas(catalogo).paraJugadores(ids.size()));
    }

    @Override
    public synchronized void incorporarPerfilesDemo(PartidaDTO foto) {
        if (partida == null) {
            return;
        }
        for (JugadorDTO dto : foto.getJugadores()) {
            Jugador jugador = partida.buscarJugador(dto.getId());
            if (jugador != null) {
                jugador.completarPerfil(dto.getNombre(), dto.getAvatar());
            }
        }
    }

    FachadaDominio(List<Jugador> jugadores, boolean anfitrion, Random azar) {
        List<Tarjeta> tablas = new CatalogoTarjetas(catalogo).paraJugadores(jugadores.size());
        Baraja baraja = anfitrion ? new Baraja(catalogo, azar) : null;
        partida = new Partida(jugadores, tablas, baraja);
    }

    FachadaDominio(List<Jugador> jugadores, int idLocal) {
        this(jugadores, false, new Random());
        this.idLocal = idLocal;
        perfilLocal = partida.buscarJugador(idLocal);
        if (perfilLocal == null) {
            throw new IllegalArgumentException("El jugador local no pertenece a la partida.");
        }
    }

    private List<Carta> crearCatalogo() {
        String[] nombres = {"El gallo", "El diablito", "La dama", "El catrín", "El paraguas", "La sirena",
            "La escalera", "La botella", "El barril", "El árbol", "El melón", "El valiente", "El gorrito",
            "La muerte", "La pera", "La bandera", "El bandolón", "El violoncello", "La garza", "El pájaro",
            "La mano", "La bota", "La luna", "El cotorro", "El borracho", "El negrito", "El corazón",
            "La sandía", "El tambor", "El camarón", "Las jaras", "El músico", "La araña", "El soldado",
            "La estrella", "El cazo", "El mundo", "El apache", "El nopal", "El alacrán", "La rosa",
            "La calavera", "La campana", "El cantarito", "El venado", "El sol", "La corona", "La chalupa",
            "El pino", "El pescado", "La palma", "La maceta", "El arpa", "La rana"};
        List<Carta> cartas = new ArrayList<Carta>();
        for (int i = 0; i < nombres.length; i++) {
            cartas.add(new Carta(i + 1, nombres[i], i + 1, "/cartas/" + (i + 1) + ".png"));
        }
        return cartas;
    }

    @Override
    public synchronized CartaDTO jalarCarta() {
        return partida == null ? null : dto(partida.jalarCarta());
    }

    @Override
    public synchronized boolean marcarCasilla(int idJugador, int posicion) throws CartaNoGritadaException {
        return partida != null && partida.marcarCasilla(idJugador, posicion);
    }

    @Override
    public synchronized boolean reclamarPremio(int idJugador, Premio metodo) {
        return partida != null && partida.reclamarPremio(idJugador, metodo);
    }

    @Override
    public synchronized boolean abandonarPartida(int idJugador) {
        return partida != null && partida.abandonarPartida(idJugador);
    }

    @Override
    public synchronized boolean isFinalizada() {
        return partida != null && partida.isFinalizada();
    }

    /**
     * El jugador local solicita el inicio si hay dos o tres participantes.
     *
     * @return
     */
    @Override
    public synchronized JugadorDTO solicitarInicio() {
        if (partida == null || perfilLocal == null || partida.getJugadores().size() < 2
                || partida.getJugadores().size() >= 4 || hayConfirmaciones()) {
            return null;
        }
        perfilLocal.setConfirmarInicio(true);
        return aDTO(perfilLocal);
    }

    /**
     * manda la alerta de responder el inicio despues de que alguien mando una
     * peticion, se utiliza el metodo actualizar para que la respuesta actualice
     * el dominio local
     *
     * @param confirmarInicio
     * @return
     */
    @Override
    public synchronized JugadorDTO responderInicio(boolean confirmarInicio) {
        if (partida == null || perfilLocal == null || !hayConfirmaciones() || perfilLocal.isConfirmarInicio()) {
            return null;
        }
        JugadorDTO respuesta = aDTO(perfilLocal);
        respuesta.setConfirmarInicio(confirmarInicio);
        actualizar(respuesta);
        return respuesta;
    }

    /**
     * se utiliza para refrescar el dominio local, despues de responder una
     * confirmacion de inicio
     *
     * @param jugador
     */
    @Override
    public synchronized void actualizar(JugadorDTO jugador) {
        Jugador registrado = partida == null ? null : partida.buscarJugador(jugador.getId());
        if (registrado == null) {
            return;
        }
        if (jugador.isConfirmarInicio()) {
            registrado.setConfirmarInicio(true);
        } else {
            for (Jugador participante : partida.getJugadores()) {
                participante.setConfirmarInicio(false);
            }
        }
    }

    /**
     * devuelve la lista de los jugadores que existen en la sesion
     *
     * @return
     */
    @Override
    public synchronized List<JugadorDTO> getJugadores() {
        if (partida == null) {
            return List.of();
        }
        List<JugadorDTO> jugadores = new ArrayList<>();
        for (Jugador jugador : partida.getJugadores()) {
            jugadores.add(aDTO(jugador));
        }
        return jugadores;
    }

    /**
     * devuelve el jugador local que esta en la sesion
     *
     * @return
     */
    @Override
    public synchronized JugadorDTO getJugadorLocal() {
        return perfilLocal == null ? null : aDTO(perfilLocal);
    }

    private boolean hayConfirmaciones() {
        for (Jugador jugador : partida.getJugadores()) {
            if (jugador.isConfirmarInicio()) {
                return true;
            }
        }
        return false;
    }

    /**
     * adaptador que transforma un jugador normal para enviarlo como dto
     *
     * @param jugador
     * @return
     */
    private JugadorDTO aDTO(Jugador jugador) {
        JugadorDTO dto = new JugadorDTO();
        dto.setId(jugador.getIdJugador());
        dto.setNombre(jugador.getNombre());
        dto.setAvatar(jugador.getAvatar());
        dto.setPuntaje(jugador.getPuntuaje());
        dto.setActivo(jugador.isActivo());
        dto.setConfirmarInicio(jugador.isConfirmarInicio());
        return dto;
    }

    private CartaDTO dto(Carta carta) {
        return carta == null ? null
                : new CartaDTO(carta.getIdCarta(), carta.getNombre(), carta.getImagenRuta());
    }

    // La foto contiene las cartas que ya salieron. El orden de la baraja queda en el dominio.
    @Override
    public synchronized PartidaDTO getEstado() {
        if (partida == null) {
            return new PartidaDTO();
        }
        List<CartaDTO> bonche = partida.getBonche().getCartasPasadas().stream().map(this::dto).toList();
        List<JugadorDTO> jugadores = new ArrayList<>();
        for (Jugador jugador : partida.getJugadores()) {
            TarjetaJugador tarjeta = jugador.getTarjeta();
            List<CartaDTO> tabla = tarjeta == null ? List.of() : tarjeta.getCartas().stream().map(this::dto).toList();
            Set<Premio> premios = EnumSet.noneOf(Premio.class);
            for (Premio metodo : Premio.values()) {
                if (partida.getGanadorMetodo(metodo) == jugador) {
                    premios.add(metodo);
                }
            }
            JugadorDTO dto = new JugadorDTO(jugador.getIdJugador(), jugador.getNombre(), tabla,
                    tarjeta == null ? new boolean[0] : tarjeta.getEstadosCasillas(), jugador.getPuntuaje(), false, jugador.isActivo(), premios);
            dto.setAvatar(jugador.getAvatar());
            jugadores.add(dto);
        }
        PartidaDTO foto = new PartidaDTO(dto(partida.getCartaActual()), bonche, jugadores, partida.getAviso(), isFinalizada(), partida.hayCartas());
        foto.setConfiguracion(partida.getConfiguracion());
        return foto;
    }

    private Jugador desdeDTO(JugadorDTO dto) {
        if (dto == null) return null;
        if (dto.getAvatar() != null && !dto.getAvatar().isBlank()) {
            return Jugador.registrar(dto.getId(), dto.getNombre(), dto.getAvatar());
        }
        return new Jugador(dto.getId(), dto.getNombre(), dto.getPuntaje());
    }

    private JugadorDTO aDTO(Jugador jugador) {
        JugadorDTO dto = new JugadorDTO(jugador.getIdJugador(), jugador.getNombre(), List.of(),
                new boolean[0], jugador.getPuntuaje(), false, jugador.isActivo(), Set.of());
        dto.setAvatar(jugador.getAvatar());
        return dto;
    }

    @Override
    public synchronized EstadoUnion registrarSolicitud(JugadorDTO solicitante) {
        if (partida == null) {
            return EstadoUnion.RECHAZADA;
        }
        return partida.registrarSolicitud(desdeDTO(solicitante));
    }

    @Override
    public synchronized EstadoUnion aprobarSolicitud(int idJugador) {
        if (partida == null) {
            return EstadoUnion.RECHAZADA;
        }
        return partida.aprobarSolicitud(idJugador);
    }

    @Override
    public synchronized EstadoUnion rechazarSolicitud(int idJugador) {
        if (partida == null) {
            return EstadoUnion.RECHAZADA;
        }
        return partida.rechazarSolicitud(idJugador);
    }

    @Override
    public synchronized List<JugadorDTO> getSolicitudesPendientes() {
        if (partida == null) {
            return List.of();
        }
        return partida.getSolicitudesPendientes().stream().map(this::aDTO).toList();
    }

    @Override
    public synchronized void incorporarEstadoRemoto(PartidaDTO foto) {
        if (foto == null) return;
        boolean esFotoSala = !foto.getJugadores().isEmpty()
                && foto.getJugadores().stream().allMatch(j -> j.getCartasTabla() == null || j.getCartasTabla().isEmpty());
        if (esFotoSala) {
            List<Jugador> remotos = foto.getJugadores().stream().map(this::desdeDTO).toList();
            if (partida == null) {
                Jugador base = perfilLocal != null ? perfilLocal : remotos.get(0);
                DTOS.ConfiguracionPartida cfg = foto.getConfiguracion() != null
                        ? foto.getConfiguracion() : DTOS.ConfiguracionPartida.PREDETERMINADA;
                partida = new Partida(base, cfg, null);
            }
            partida.incorporarJugadoresSala(remotos, foto.getAviso());
            return;
        }
        if (partida == null || partida.getJugadores().size() < 2) return;
        // Revisamos los tableros antes de cambiar la partida.
        for (JugadorDTO otro : foto.getJugadores()) {
            Jugador jugador = partida.buscarJugador(otro.getId());
            if (jugador == null) {
                throw new IllegalArgumentException("Jugador desconocido.");
            }
            TarjetaJugador tabla = partida.getTarjetaJugador(jugador);
            if (otro.getCartasTabla().size() != 16 || otro.getCasillasMarcadas().length != 16) {
                throw new IllegalArgumentException("La tabla debe tener 16 casillas.");
            }
            for (int i = 0; i < 16; i++) {
                if (tabla.obtenerCarta(i).getIdCarta() != otro.getCartasTabla().get(i).getId()) {
                    throw new IllegalArgumentException("No coincide el tablero.");
                }
            }
        }

        incorporarPerfilesDemo(foto);
        List<Carta> historial = new ArrayList<>();
        for (CartaDTO carta : foto.getCartasGritadas()) {
            int id = carta.getId();
            if (id >= 1 && id <= catalogo.size()) {
                historial.add(catalogo.get(id - 1));
            }
        }
        boolean cantoVigente = partida.incorporarCanto(historial, foto.isHayCartas());
        boolean estabaFinalizada = partida.isFinalizada();
        for (JugadorDTO otro : foto.getJugadores()) {
            Jugador jugador = partida.buscarJugador(otro.getId());
            TarjetaJugador tabla = partida.getTarjetaJugador(jugador);
            boolean[] marcas = otro.getCasillasMarcadas();
            for (int i = 0; i < marcas.length; i++) {
                // Sumamos las marcas aceptadas por el otro par y conservamos las locales.
                if (marcas[i]) {
                    tabla.marcarCasilla(i);
                }
            }
            if (!otro.isActivo()) {
                jugador.abandonar();
            }
            for (Premio premio : otro.getPremios()) {
                partida.incorporarPremio(jugador, premio);
            }
        }
        boolean cierreNuevo = foto.isFinalizada() && !estabaFinalizada;
        if (cierreNuevo || (cantoVigente && (!estabaFinalizada || foto.isFinalizada()))) {
            partida.setAviso(foto.getAviso());
        }
        if (foto.isFinalizada() || !partida.hayCartas()
                || partida.getJugadores().stream().filter(Jugador::isActivo).count() < 2) {
            partida.cancelarPartida();
        }
        Jugador ganador = partida.getGanador();
        if (ganador != null) {
            partida.setAviso(ganador.getNombre() + " consiguió Buenas. ¡Partida finalizada!");
        }
    }
}
