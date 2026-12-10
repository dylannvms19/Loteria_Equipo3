package DTOS;

import Directorio.DireccionPar;

public record PeticionRegistroDTO(Operacion operacion, DireccionPar origen,
        ConfiguracionPartida ajustes, JugadorDTO.Avatar avatar, String nombre) implements IContenidoMensaje {
    public enum Operacion { RESERVAR, PUBLICAR, PREPARAR_DEMO, SALIR }
}
