/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package Mensajeria;

import DTOS.PartidaDTO;

/**
 * Expone el remitente y la foto del sobre que Mensajería está notificando.
 * @author MrGam
 */
public interface IConsultaMensaje {

    DTOS.RespuestaRegistroDTO getRespuestaRegistro();

    default DTOS.SesionDemoDTO getSesionDemo() { return null; }

    int getRemitente();

    PartidaDTO getPartida();
}
