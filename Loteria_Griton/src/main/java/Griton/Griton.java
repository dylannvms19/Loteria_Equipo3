/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Griton;

import Dominio.IDominio;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;

/**
 * Pide cartas al dominio y anuncia cada extracción. El reloj entrega sus tareas al hilo de Swing.
 * @author josma
 */
public class Griton implements IGriton {

    private final IDominio dominio;
    private final Runnable anunciarCarta;
    private ScheduledExecutorService reloj;
    private int intervalo = 3000;

    public Griton(IDominio dominio, Runnable anunciarCarta) {
        this.dominio = dominio;
        this.anunciarCarta = anunciarCarta;
    }

    @Override
    public void iniciar() {
        
        //Si la partida ya se acabo o el reloj ya se inicio, regresa
        if (reloj != null || dominio.isFinalizada()) {
            return;
        }
        //Creamos el reloj que estara ejecutando la tarea de andar gritando cartas
        reloj = Executors.newSingleThreadScheduledExecutor(r -> new Thread(r, "loteria-griton"));
        //Le creamos una copia con la finalidad de no duplicar las tareas
        final ScheduledExecutorService actual = reloj;
        // Cada intervalo que ha sido contado el reloj deja un encargo en el hilo de Swing, para que el dominio y
        // las vistas sólo se toquen desde ese hilo
        reloj.scheduleWithFixedDelay(() -> SwingUtilities.invokeLater(() -> {
            if (reloj == actual) {
                siguiente();
            }
        }), intervalo, intervalo, TimeUnit.MILLISECONDS);
    }

    @Override
    public void detener() {
        //Si el reloj sigue corriendo
        if (reloj != null) {
            //Cortamos/terminamos
            reloj.shutdown();
            reloj = null;
        }
    }

    @Override
    public void siguiente() {
        if (!dominio.isFinalizada() && dominio.jalarCarta() != null) {
            anunciarCarta.run();
        }
    }

    @Override
    public boolean isAutomatico() {
        //Regresa si el reloj esta en automatico o no
        return reloj != null;
    }

    @Override
    public void cambiarIntervalo(int ms) {
        if (ms < 1000) {
            throw new IllegalArgumentException("El minimo de tiempo es un segundo.");
        }

        boolean reanudar = isAutomatico();
        detener();
        intervalo = ms;
        if (reanudar) {
            iniciar();
        }

    }

    @Override
    public int getIntervalo() {
        return intervalo;
    }

}
