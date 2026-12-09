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
    private final Random azar;

    public Baraja(List<Carta> cartas) {
        this(cartas, new Random());
    }

    Baraja(List<Carta> cartas, Random azar) {
        this(cartas, azar, true);
    }

    /**
     * con barajarAhora en false el mazo queda en orden hasta que el anfitrión
     * llama justo antes de iniciar el gritón
     */
    Baraja(List<Carta> cartas, Random azar, boolean barajarAhora) {
        this.azar = azar;
        this.cartas = new ArrayDeque<>(cartas);
        if (barajarAhora) {
            barajar();
        }
    }

    //Revuelve las cartas que quedan en el mazo
    public void barajar() {
        List<Carta> orden = new ArrayList<>(cartas);
        Collections.shuffle(orden, azar);
        cartas.clear();
        cartas.addAll(orden);
    }

    public Carta extraerCarta() {
        return cartas.pollFirst();
    }

    boolean hayCartas() {
        return !cartas.isEmpty();
    }
}
