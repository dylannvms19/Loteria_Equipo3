package Dominio;

import DTOS.CartaDTO;
import DTOS.JugadorDTO.Premio;
import DTOS.PartidaDTO;
import java.util.List;

public interface IDominio {
    record Participante(int id, String nombre) { }

    static IDominio crear(List<Participante> participantes) {
        return crear(participantes, false);
    }

    static IDominio crear(List<Participante> participantes, boolean anfitrion) {
        List<Jugador> jugadores = participantes.stream()
                .map(p -> new Jugador(p.id(), p.nombre(), 0)).toList();
        return new FachadaDominio(jugadores, anfitrion, new java.util.Random());
    }

    CartaDTO jalarCarta();
    boolean marcarCasilla(int idJugador, int posicion) throws CartaNoGritadaException;
    boolean reclamarPremio(int idJugador, Premio metodo);
    boolean abandonarPartida(int idJugador);
    boolean isFinalizada();
    PartidaDTO getEstado();
    void incorporarEstadoRemoto(PartidaDTO foto);
}
