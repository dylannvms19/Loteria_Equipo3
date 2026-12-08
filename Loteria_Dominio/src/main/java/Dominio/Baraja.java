/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dominio;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Random;
import java.util.Collections;
import java.util.List;

/**
 * Baraja una sola vez y entrega la carta de la cima en cada extracción.
 * @author Ori
 */
class Baraja {

    private final Deque<Carta> cartas;

    public Baraja(List<Carta> cartas) {
        this(cartas, new Random());
    }

    Baraja(List<Carta> cartas, Random azar) {
        List<Carta> orden = new ArrayList<>(cartas);
        Collections.shuffle(orden, azar);
        this.cartas = new ArrayDeque<>(orden);
    }

    public Carta extraerCarta() {
        return cartas.pollFirst();
    }

    boolean hayCartas() {
        return !cartas.isEmpty();
    }
}
