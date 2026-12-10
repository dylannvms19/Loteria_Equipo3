/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package MVC_IniciarPartida;

import DTOS.JugadorDTO;
import DTOS.TarjetaDTO;
import java.util.List;

/**
 * Interfaz del Modelo que trae consultas que la vista puede hacer 
 * @author josma
 */
public interface IModeloIniciarPartida {
    /** Las 16 tarjetas del catálogo, marcadas como ocupadas o libres */
    List<TarjetaDTO> getTarjetas();

    /** La tarjeta que apartó el jugador local, o null si todavía no tiene */
    TarjetaDTO getTarjetaSeleccionada();

    boolean isSeleccionHabilitada();

    /** Los demás jugadores de la partida (sin el jugador local) */
    List<JugadorDTO> getJugadores();

    String getAviso();
}
