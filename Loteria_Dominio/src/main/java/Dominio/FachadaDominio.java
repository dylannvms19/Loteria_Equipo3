package Dominio;

import static Dominio.IDominio.PREFIJO_CARTA;
import Dominio.Partida.MetodoVictoria;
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
public class FachadaDominio implements IDominio {

    private final Partida partida;

    public FachadaDominio(List<Jugador> jugadores) {
        this(jugadores,new Random());
    }
    public FachadaDominio(List<Jugador> jugadores,Random azar) {
        List<Carta> catalogo = crearCatalogo();
        List<Tarjeta> tablas = new CatalogoTarjetas(catalogo).paraJugadores(jugadores.size());
        partida = new Partida(jugadores, tablas, new Baraja(catalogo,azar));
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

    private Jugador jugadorValido(Jugador solicitado) {
        if (solicitado == null) {
            return null;
        }
        Jugador j = partida.buscarJugador(solicitado.getIdJugador());
        return j != null && j.isActivo() ? j : null;
    }

    @Override
    public synchronized Carta jalarCarta() {
        if (partida.isFinalizada()) {
            return partida.getCartaActual();
        }
        Carta carta = partida.getBaraja().extraerCarta();
        registrarExtraccion(carta);
        return carta;
    }

    private void registrarExtraccion(Carta carta) {
        if (carta != null) {
            partida.registrarCarta(carta);
            partida.setAviso("Carta gritada: " + carta.getNombre());
        }
        if (!hayCartas()) {
            partida.cancelarPartida();
            partida.setAviso("Se acabó el mazo.");
        }
    }

    @Override
    public synchronized void registrarCartaGritada(int idCarta) {
        if (partida.isFinalizada()) {
            return;
        }
        Carta carta = partida.getBaraja().buscarCarta(idCarta);
        if (carta == null) {
            partida.setAviso("Carta desconocida: " + idCarta);
            return;
        }
        // Un mensaje repetido no duplica el bonche ni devuelve cartas a la baraja.
        if (partida.getBonche().validaCarta(carta)) {
            return;
        }
        registrarExtraccion(partida.getBaraja().retirarCarta(idCarta));
    }

    @Override
    public synchronized void aplicarMensaje(String mensaje) {
        if (partida.isFinalizada()) {
            return;
        }
        if (mensaje == null || !mensaje.startsWith(PREFIJO_CARTA)) {
            partida.setAviso("Mensaje de prueba no reconocido.");
            return;
        }
        try {
            registrarCartaGritada(Integer.parseInt(mensaje.substring(PREFIJO_CARTA.length()).trim()));
        } catch (NumberFormatException ex) {
            partida.setAviso("El mensaje debe tener la forma CARTA:numero.");
        }
    }

    @Override
    public synchronized boolean marcarCasilla(Jugador solicitado, int posicion) {
        if (partida.isFinalizada()) {
            return false;
        }
        Jugador j = jugadorValido(solicitado);
        if (j == null) {
            partida.setAviso("Jugador no disponible.");
            return false;
        }
        return partida.marcarCasilla(j,posicion);
    }

    @Override
    public synchronized boolean reclamarPremio(Jugador solicitado, MetodoVictoria metodo) {
        if (partida.isFinalizada()) {
            return false;
        }
        Jugador j = jugadorValido(solicitado);
        if (j == null || metodo == null) {
            partida.setAviso("Reclamación no válida.");
            return false;
        }
        Jugador anterior = partida.getGanadorMetodo(metodo);
        if (anterior != null) {
            partida.setAviso(nombreMetodo(metodo) + " ya fue reclamado por " + anterior.getNombre() + ".");
            return false;
        }
        boolean[] marcas = partida.getTarjetaJugador(j).getEstadosCasillas();
        if (!cumplePatron(marcas, metodo)) {
            partida.setAviso(j.getNombre() + ": todavía no completas " + nombreMetodo(metodo) + ".");
            return false;
        }
        partida.registrarReclamacion(j, metodo);
        partida.setAviso(j.getNombre() + " consiguió " + nombreMetodo(metodo) + ": +"
                + partida.getPuntosMetodo(metodo) + " puntos."
                + (metodo == MetodoVictoria.BUENAS ? " ¡Partida finalizada!" : ""));
        if(metodo==MetodoVictoria.BUENAS) partida.setAviso(j.getNombre()+" consiguió Buenas. ¡Partida finalizada!");
        return true;
    }

    // Las posiciones van del 0 al 15, por filas. Cada método revisa una figura distinta en esa misma tabla.
    private boolean cumplePatron(boolean[] m, MetodoVictoria metodo) {
        if (metodo == MetodoVictoria.BUENAS) {
            for (boolean marcada : m) {
                if (!marcada) {
                    return false;
                }
            }
            return true;
        }
        if (metodo == MetodoVictoria.CUATRO_ESQUINAS) {
            return m[0] && m[3] && m[12] && m[15];
        }
        if (metodo == MetodoVictoria.CENTRO) {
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

    private String nombreMetodo(MetodoVictoria metodo) {
        if (metodo == MetodoVictoria.CUATRO_ESQUINAS) {
            return "Cuatro esquinas";
        }
        if (metodo == MetodoVictoria.CHORRO) {
            return "Chorro";
        }
        if (metodo == MetodoVictoria.CENTRO) {
            return "Centro";
        }
        return "Buenas";
    }

    @Override
    public synchronized void abandonarPartida(Jugador solicitado) {
        if (partida.isFinalizada()) {
            return;
        }
        Jugador j = jugadorValido(solicitado);
        if (j == null) {
            return;
        }
        j.abandonar();
        int activos = 0;
        for (Jugador item : partida.getJugadores()) {
            if (item.isActivo()) {
                activos++;
            }
        }
        partida.setAviso(j.getNombre() + " abandonó la partida.");
        if (activos < 2) {
            partida.cancelarPartida();
            partida.setAviso("Partida cancelada: quedan menos de dos jugadores.");
        }
    }

    @Override
    public List<Carta> getCartasTabla(Jugador j) {
        List<Carta> cartas = new ArrayList<Carta>();
        if (j != null && partida.buscarJugador(j.getIdJugador()) != null) {
            TarjetaJugador t = partida.getTarjetaJugador(j);
            for (int i = 0; i < 16; i++) {
                cartas.add(t.obtenerCarta(i));
            }
        }
        return cartas;
    }

    @Override
    public boolean[] getCasillasMarcadas(Jugador j) {
        return j != null && partida.buscarJugador(j.getIdJugador()) != null
                ? partida.getTarjetaJugador(j).getEstadosCasillas() : new boolean[16];
    }

    @Override
    public Carta getCartaActual() {
        return partida.getCartaActual();
    }

    @Override
    public List<Carta> getCartasGritadas() {
        return partida.getBonche().getCartasPasadas();
    }

    @Override
    public List<ResumenJugador> getJugadores() {
        List<ResumenJugador> lista = new ArrayList<ResumenJugador>();
        for (Jugador j : partida.getJugadores()) {
            lista.add(new ResumenJugador(j.getIdJugador(), j.getNombre(), getCartasTabla(j),
                    getCasillasMarcadas(j), j.getPuntuaje(), j.isActivo()));
        }
        return lista;
    }

    @Override
    public int getPuntaje(Jugador j) {
        Jugador real = j == null ? null : partida.buscarJugador(j.getIdJugador());
        return real == null ? 0 : real.getPuntuaje();
    }

    @Override
    public String getAviso() {
        return partida.getAviso();
    }

    @Override
    public boolean isFinalizada() {
        return partida.isFinalizada();
    }

    @Override
    public boolean hayCartas() {
        return partida.getBaraja().hayCartas();
    }

    private CartaDTO dto(Carta carta) {
        return carta == null ? null
                : new CartaDTO(carta.getIdCarta(), carta.getNombre(), carta.getImagenRuta());
    }

    // La foto contiene las cartas que ya salieron. El orden de la baraja queda en el dominio.
    @Override
    public synchronized PartidaDTO getEstado() {
        List<CartaDTO> bonche = getCartasGritadas().stream().map(this::dto).toList();
        List<JugadorDTO> jugadores = new ArrayList<>();
        for (Jugador jugador : partida.getJugadores()) {
            List<CartaDTO> tabla = getCartasTabla(jugador).stream().map(this::dto).toList();
            Set<Premio> premios = EnumSet.noneOf(Premio.class);
            for (MetodoVictoria metodo : MetodoVictoria.values()) {
                if (partida.getGanadorMetodo(metodo) == jugador) {
                    premios.add(Premio.valueOf(metodo.name()));
                }
            }
            jugadores.add(new JugadorDTO(jugador.getIdJugador(), jugador.getNombre(), tabla,
                    getCasillasMarcadas(jugador), jugador.getPuntuaje(), false, jugador.isActivo(), premios));
        }
        return new PartidaDTO(dto(getCartaActual()), bonche, jugadores, getAviso(), isFinalizada(), hayCartas());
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

        for (CartaDTO carta : foto.getCartasGritadas()) {
            partida.registrarCarta(partida.getBaraja().retirarCarta(carta.getId()));
        }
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
                partida.incorporarPremio(jugador, MetodoVictoria.valueOf(premio.name()));
            }
        }
        // La foto no indica su orden entre pares. Queda pendiente decidir qué carta actual
        // y qué aviso prevalecen cuando llegan fotos atrasadas o simultáneas.
        if (!isFinalizada() || foto.isFinalizada()) {
            partida.setAviso(foto.getAviso());
        }
        if (foto.isFinalizada() || !hayCartas()
                || partida.getJugadores().stream().filter(Jugador::isActivo).count() < 2) {
            partida.cancelarPartida();
        }
        Jugador ganador = partida.getGanador();
        if (ganador != null) {
            partida.setAviso(ganador.getNombre() + " consiguió Buenas. ¡Partida finalizada!");
        }
    }
}
