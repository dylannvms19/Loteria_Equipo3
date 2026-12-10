package Dominio;

import DTOS.JugadorDTO;
import java.util.ArrayList;
import java.util.List;

public interface IDominioSalaEspera {

    static IDominioSalaEspera crear(List<JugadorDTO> participantes, int idLocal) {
        List<Jugador> jugadores = new ArrayList<>();

        for (JugadorDTO participante : participantes) {
            Jugador jugador = participante.getAvatar() == null
                    ? new Jugador(participante.getId(), participante.getNombre(), 0)
                    : Jugador.registrar(participante.getId(), participante.getNombre(), participante.getAvatar());
            jugador.sumarPuntos(participante.getPuntaje());
            jugadores.add(jugador);
        }
        return new FachadaDominio(jugadores, idLocal);
    }

    JugadorDTO solicitarInicio();

    JugadorDTO responderInicio(boolean confirmarInicio);

    void actualizar(JugadorDTO jugador);

    List<JugadorDTO> getJugadores();

    JugadorDTO getJugadorLocal();
}
