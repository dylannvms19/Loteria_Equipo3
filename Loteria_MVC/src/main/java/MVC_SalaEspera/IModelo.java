package MVC_SalaEspera;

import DTOS.JugadorDTO;
import java.util.List;

public interface IModelo {

    List<JugadorDTO> getJugadores();

    JugadorDTO getJugadorLocal();

}
