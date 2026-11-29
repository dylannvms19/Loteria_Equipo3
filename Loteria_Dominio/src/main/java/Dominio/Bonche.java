/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dominio;

import java.util.ArrayList;
import java.util.List;

/**
 * Aqui quedan las cartas que ya salieron. Se consulta el bonche para saber  si el jugador tiene derechp a marcar
 * @author Ori
 */
public class Bonche {

    private List<Carta> cartasPasadas = new ArrayList<Carta>();

    public List<Carta> getCartasPasadas() {
        return List.copyOf(cartasPasadas);
    }

   public void registrarCartaGritada(Carta carta) {
       if (carta != null && !validaCarta(carta)) cartasPasadas.add(carta);
    }

    public boolean validaCarta(Carta carta) {
        for (Carta c : cartasPasadas) {
            if (c.equals(carta)) {
                return true;
            }
        }
        return false;
    }
}
