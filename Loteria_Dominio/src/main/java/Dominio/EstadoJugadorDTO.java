package Dominio;

import DTOS.CartaDTO;
import DTOS.JugadorDTO;
import Dominio.Partida.MetodoVictoria;
import java.util.List;
import java.util.Set;

/** La foto del jugador incluye los datos de Jugar que faltan en el DTO compartido. */
final class EstadoJugadorDTO extends JugadorDTO {

    private static final long serialVersionUID = 1L;

    private final boolean activo;
    private final Set<MetodoVictoria> premios;

    EstadoJugadorDTO(Jugador jugador, List<CartaDTO> tabla, boolean[] marcas, Set<MetodoVictoria> premios) {
        super(jugador.getIdJugador(), jugador.getNombre(), tabla, marcas, jugador.getPuntuaje(), false);
        this.activo = jugador.isActivo();
        this.premios = Set.copyOf(premios);
    }

    boolean isActivo() {
        return activo;
    }

    Set<MetodoVictoria> getPremios() {
        return premios;
    }
}
