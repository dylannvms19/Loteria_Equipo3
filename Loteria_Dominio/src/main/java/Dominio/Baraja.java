/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Aqui quedan las cartas que todavia se pueden gritar. Al jalar una pues deja
 * de estar disponible
 *
 * @author Ori
 */
public class Baraja {

    private List<Carta> cartas;
    private List<Carta> catalogo;

    public Baraja(List<Carta> cartas) {
        this(cartas, new java.util.Random());
    }

    Baraja(List<Carta> cartas, java.util.Random azar) {
        this.catalogo = new ArrayList<Carta>(cartas);
        this.cartas = new ArrayList<Carta>(cartas);
        Collections.shuffle(this.cartas, azar);
    }

    public Carta extraerCarta() {
        if (cartas.isEmpty()) {
            return null;
        }
        return cartas.remove(0);
    }

    public boolean hayCartas() {
        return !cartas.isEmpty();
    }

    public Carta buscarCarta(int idCarta) {
        for (Carta c : catalogo) {
            if (c.getIdCarta() == idCarta) {
                return c;
            }
        }
        return null;
    }

    public Carta retirarCarta(int idCarta) {
        for (int i = 0; i < cartas.size(); i++) {
            if (cartas.get(i).getIdCarta() == idCarta) {
                return cartas.remove(i);
            }
        }
        return null;
    }
}
