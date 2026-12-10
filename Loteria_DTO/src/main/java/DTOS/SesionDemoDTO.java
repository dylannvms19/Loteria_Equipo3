package DTOS;

import Directorio.DireccionPar;
import java.util.List;

public record SesionDemoDTO(List<Asiento> participantes, String aviso) implements IContenidoMensaje {
    public record Asiento(DireccionPar direccion, String nombre, JugadorDTO.Avatar avatar) implements java.io.Serializable { }

    public SesionDemoDTO {
        participantes = List.copyOf(participantes);
    }
}
