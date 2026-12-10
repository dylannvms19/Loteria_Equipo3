package MVC_SolicitarUnirse;

import DTOS.EstadoUnion;
import DTOS.JugadorDTO;
import java.util.List;

/** Interfaz de solo lectura que las vistas de CU2 consultan al recibir update(). */
public interface IModeloUnirse {

    EstadoUnion getEstado();

    String getAviso();

    List<JugadorDTO> getJugadores();

    List<JugadorDTO> getSolicitudesPendientes();
}
