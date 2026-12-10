package DTOS;

import java.io.Serializable;

/** Ciclo de vida de la partida durante admisión y juego. */
public enum EstadoPartida implements Serializable {
    EN_ESPERA,
    LISTA_PARA_INICIAR,
    EN_CURSO,
    FINALIZADA
}
