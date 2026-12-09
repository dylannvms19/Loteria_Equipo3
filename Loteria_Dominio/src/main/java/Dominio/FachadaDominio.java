package Dominio;

import java.util.ArrayList;
import java.util.Set;
import java.util.List;
import java.util.Random;
import java.util.EnumSet;
import DTOS.CartaDTO;
import DTOS.JugadorDTO;
import DTOS.JugadorDTO.Premio;
import DTOS.PartidaDTO;
import DTOS.TarjetaDTO;

/**
 * Esta es la entrada del MVC a las reglas del juego. También arma la foto pública e incorpora la que llega del otro par
 * @author ori
 */
class FachadaDominio implements IDominio {
    private final Partida partida;
    private final List<Carta> catalogo = crearCatalogo();
    private final CatalogoTarjetas catalogoTarjetas = new CatalogoTarjetas(catalogo);
    // CU4 jos true cuando los jugadores escogen su tarjeta en lugar de recibirla al crear la partida
    //Esto es temporal hasta ya integrar todos lo cu 
    private final boolean seleccionDeTarjetas;

    FachadaDominio(List<Jugador> jugadores, boolean anfitrion, Random azar) {
        this(jugadores, anfitrion, azar, false);
    }

    FachadaDominio(List<Jugador> jugadores, boolean anfitrion, Random azar, boolean seleccionDeTarjetas) {
        this.seleccionDeTarjetas = seleccionDeTarjetas;
        if (seleccionDeTarjetas) {
            Baraja baraja = anfitrion ? new Baraja(catalogo, azar, false) : null;
            partida = new Partida(jugadores, baraja);
        } else {
            List<Tarjeta> tablas = catalogoTarjetas.paraJugadores(jugadores.size());
            Baraja baraja = anfitrion ? new Baraja(catalogo, azar) : null;
            partida = new Partida(jugadores, tablas, baraja);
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
        return dto(partida.jalarCarta());
    }

    @Override
    public synchronized boolean marcarCasilla(int idJugador, int posicion) throws CartaNoGritadaException {
        return partida.marcarCasilla(idJugador, posicion);
    }

    @Override
    public synchronized boolean reclamarPremio(int idJugador, Premio metodo) {
        return partida.reclamarPremio(idJugador, metodo);
    }

    @Override
    public synchronized boolean abandonarPartida(int idJugador) {
        return partida.abandonarPartida(idJugador);
    }

    @Override
    public synchronized boolean isFinalizada() {
        return partida.isFinalizada();
    }
    //--------------------------------------------------------------------------
    // ---------------- CU4 Iniciar partida ------------------------------------
    //--------------------------------------------------------------------------

    @Override
    public synchronized List<TarjetaDTO> getTarjetasDisponibles() {
        List<TarjetaDTO> tarjetas = new ArrayList<>();
        for (Tarjeta tarjeta : catalogoTarjetas.getTarjetas()) {
            List<CartaDTO> cartas = tarjeta.getCartas().stream().map(this::dto).toList();
            tarjetas.add(new TarjetaDTO(tarjeta.getNumeroTabla(), cartas,
                    partida.isTarjetaOcupada(tarjeta.getNumeroTabla())));
        }
        return tarjetas;
    }

    @Override
    public synchronized boolean apartarTarjeta(int idJugador, int idTarjeta) {
        Tarjeta tarjeta = catalogoTarjetas.buscar(idTarjeta);
        boolean adjudicada = partida.apartarTarjeta(idJugador, tarjeta);
        Jugador jugador = partida.buscarJugador(idJugador);
        if (adjudicada) {
            partida.setAviso(jugador.getNombre() + " apartó la tarjeta " + idTarjeta + ".");
        }
        return adjudicada;
    }

    @Override
    public synchronized boolean todosTienenTarjeta() {
        return partida.todosTienenTarjeta();
    }

    @Override
    public synchronized void barajar() {
        partida.barajar();
    }
    
    //--------------------------------------------------------------------------
    // ---------------- FIN CU4 Iniciar partida ------------------------------------
    //--------------------------------------------------------------------------

    /**
     * CU4 Jos registra la tarjeta que otro par informó para un jugador, donde si dos pares
     * apartaron la misma tarjeta al mismo tiempo, se la queda el jugador con el id menor
     * Regresa false si no hay tabla que sincronizar.
     */
    private boolean incorporarTarjetaRemota(Jugador jugador, JugadorDTO otro) {
        if (otro.getCartasTabla() == null || otro.getCartasTabla().isEmpty()) {
            return false;
        }
        Tarjeta remota = buscarPorCartas(otro.getCartasTabla());
        if (remota == null) {
            throw new IllegalArgumentException("La tabla recibida no existe en el catálogo.");
        }
        if (jugador.tieneTarjeta()) {
            // Si no coincide, este par ya resolvió el empate a favor de otro jugador.
            return jugador.getTarjeta().getTarjeta().getNumeroTabla() == remota.getNumeroTabla();
        }
        Jugador dueno = duenoDe(remota.getNumeroTabla());
        if (dueno != null) {
            if (dueno.getIdJugador() < jugador.getIdJugador()) {
                return false;
            }
            // Se la quitamos al de id mayor para dársela al de id menor
            dueno.asignarTarjeta(null);
        }
        return partida.apartarTarjeta(jugador.getIdJugador(), remota);
    }

    private Tarjeta buscarPorCartas(List<CartaDTO> cartas) {
        for (Tarjeta tarjeta : catalogoTarjetas.getTarjetas()) {
            List<Carta> propias = tarjeta.getCartas();
            boolean iguales = propias.size() == cartas.size();
            for (int i = 0; iguales && i < propias.size(); i++) {
                iguales = propias.get(i).getIdCarta() == cartas.get(i).getId();
            }
            if (iguales) {
                return tarjeta;
            }
        }
        return null;
    }

    private Jugador duenoDe(int numeroTabla) {
        for (Jugador jugador : partida.getJugadores()) {
            if (jugador.tieneTarjeta() && jugador.getTarjeta().getTarjeta().getNumeroTabla() == numeroTabla) {
                return jugador;
            }
        }
        return null;
    }

    private CartaDTO dto(Carta carta) {
        return carta == null ? null
                : new CartaDTO(carta.getIdCarta(), carta.getNombre(), carta.getImagenRuta());
    }

    // La foto contiene las cartas que ya salieron. El orden de la baraja queda en el dominio.
    @Override
    public synchronized PartidaDTO getEstado() {
        List<CartaDTO> bonche = partida.getBonche().getCartasPasadas().stream().map(this::dto).toList();
        List<JugadorDTO> jugadores = new ArrayList<>();
        for (Jugador jugador : partida.getJugadores()) {
            // CU4 jos mientras escoge, el jugador viaja sin tabla y con 16 casillas vacías
            List<CartaDTO> tabla = jugador.tieneTarjeta()
                    ? jugador.getTarjeta().getCartas().stream().map(this::dto).toList() : List.of();
            boolean[] marcas = jugador.tieneTarjeta() ? jugador.getTarjeta().getEstadosCasillas() : new boolean[16];
            Set<Premio> premios = EnumSet.noneOf(Premio.class);
            for (Premio metodo : Premio.values()) {
                if (partida.getGanadorMetodo(metodo) == jugador) {
                    premios.add(metodo);
                }
            }
            jugadores.add(new JugadorDTO(jugador.getIdJugador(), jugador.getNombre(), tabla,
                    marcas, jugador.getPuntuaje(), false, jugador.isActivo(), premios));
        }
        return new PartidaDTO(dto(partida.getCartaActual()), bonche, jugadores, partida.getAviso(), isFinalizada(), partida.hayCartas());
    }

    @Override
    public synchronized void incorporarEstadoRemoto(PartidaDTO foto) {
        // Revisamos los tableros antes de cambiar la partida
        List<JugadorDTO> sincronizables = new ArrayList<>();
        for (JugadorDTO otro : foto.getJugadores()) {
            Jugador jugador = partida.buscarJugador(otro.getId());
            if (jugador == null) {
                throw new IllegalArgumentException("Jugador desconocido.");
            }
            if (seleccionDeTarjetas && !incorporarTarjetaRemota(jugador, otro)) {
                // CU4 jos el otro par todavía no conoce la tarjeta de este jugador
                continue;
            }
            sincronizables.add(otro);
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

        List<Carta> historial = new ArrayList<>();
        for (CartaDTO carta : foto.getCartasGritadas()) {
            int id = carta.getId();
            if (id >= 1 && id <= catalogo.size()) {
                historial.add(catalogo.get(id - 1));
            }
        }
        boolean cantoVigente = partida.incorporarCanto(historial, foto.isHayCartas());
        boolean estabaFinalizada = partida.isFinalizada();
        for (JugadorDTO otro : sincronizables) {
            Jugador jugador = partida.buscarJugador(otro.getId());
            TarjetaJugador tabla = partida.getTarjetaJugador(jugador);
            boolean[] marcas = otro.getCasillasMarcadas();
            for (int i = 0; i < marcas.length; i++) {
                // Sumamos las marcas aceptadas por el otro par y conservamos las locales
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
