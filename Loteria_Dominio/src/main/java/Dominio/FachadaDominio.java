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

/**
 * Esta es la entrada del MVC a las reglas del juego. También arma la foto pública e incorpora la que llega del otro par
 * @author ori
 */
class FachadaDominio implements IDominio {

    private final Partida partida;
    private final List<Carta> catalogo = crearCatalogo();

    FachadaDominio(List<Jugador> jugadores, boolean anfitrion, Random azar) {
        List<Tarjeta> tablas = new CatalogoTarjetas(catalogo).paraJugadores(jugadores.size());
        Baraja baraja = anfitrion ? new Baraja(catalogo, azar) : null;
        partida = new Partida(jugadores, tablas, baraja);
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
            List<CartaDTO> tabla = jugador.getTarjeta().getCartas().stream().map(this::dto).toList();
            Set<Premio> premios = EnumSet.noneOf(Premio.class);
            for (Premio metodo : Premio.values()) {
                if (partida.getGanadorMetodo(metodo) == jugador) {
                    premios.add(metodo);
                }
            }
            jugadores.add(new JugadorDTO(jugador.getIdJugador(), jugador.getNombre(), tabla,
                    jugador.getTarjeta().getEstadosCasillas(), jugador.getPuntuaje(), false, jugador.isActivo(), premios));
        }
        return new PartidaDTO(dto(partida.getCartaActual()), bonche, jugadores, partida.getAviso(), isFinalizada(), partida.hayCartas());
    }

    @Override
    public synchronized void incorporarEstadoRemoto(PartidaDTO foto) {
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
