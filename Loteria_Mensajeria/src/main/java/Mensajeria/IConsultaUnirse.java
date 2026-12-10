package Mensajeria;

import DTOS.AvisoIngreso;
import DTOS.RespuestaUnirse;
import DTOS.SolicitudUnirse;

/** Interfaz de consulta de solo lectura entregada a IReceptorUnirse al recibir un mensaje (Observer). */
public interface IConsultaUnirse {

    TipoMensajeUnirse getTipo();

    SolicitudUnirse getSolicitud();

    RespuestaUnirse getRespuesta();

    AvisoIngreso getAvisoIngreso();
}
