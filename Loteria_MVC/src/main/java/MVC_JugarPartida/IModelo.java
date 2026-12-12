/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package MVC_JugarPartida;

import DTOS.CartaDTO;
import DTOS.ConfiguracionPartida;
import DTOS.JugadorDTO;
import java.util.List;

/**
 * Ofrece a la vista consultas de la partida local.
 * @author josma
 */
public interface IModelo {

    //Obtener la tarjeta del jugador
    List<CartaDTO> getCartasTabla();

    //Obtener las casillas marcadas
    boolean[] getCasillasMarcadas();

    //Obtener la carta actual del baraja 
    CartaDTO getCartaActual();

    /** Últimas cartas visibles según la dificultad de la partida. */
    List<CartaDTO> getCartasGritadas();

    //Obtener el resumen de los jugadores sin el jugador consultante
    List<JugadorDTO> getJugadores();

    record Posicion(int puesto, String nombre, int puntaje) {}

    List<Posicion> getPosiciones();

    //Obtener el puntaje del jugador
    int getPuntaje();

    /** Mensaje de estado para mostrar en el marcador. */
    String getAviso();

    //Metodo para saber si la partida esta finalizada o cancelada
    boolean isFinalizada();

    boolean isIniciada();

    //Metodo para saber si es que aún hay cartas en la baraja
    boolean hayCartas();

    //Método para saber si el gritón esta en modo automatico 
    boolean isAutomatico();

    // Intervalo del modo automático, en milisegundos. 
    int getIntervalo();

    ConfiguracionPartida getConfiguracion();

    boolean isJugadorActivo();
}
