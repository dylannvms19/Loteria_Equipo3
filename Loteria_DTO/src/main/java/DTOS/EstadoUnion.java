package DTOS;

import java.io.Serializable;

/** Estado del proceso de solicitud de unión a una partida (CU2). */
public enum EstadoUnion implements Serializable {
    SIN_SOLICITAR,
    ESPERANDO,
    APROBADA,
    RECHAZADA,
    PARTIDA_LLENA,
    PARTIDA_INICIADA
}
