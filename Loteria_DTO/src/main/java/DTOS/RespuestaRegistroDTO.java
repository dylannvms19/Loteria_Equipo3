package DTOS;

import Directorio.DireccionPar;

public record RespuestaRegistroDTO(EstadoRegistro estado, DireccionPar anfitrion,
        ConfiguracionPartida ajustes, String aviso, int idRegistrado) implements IContenidoMensaje { }
