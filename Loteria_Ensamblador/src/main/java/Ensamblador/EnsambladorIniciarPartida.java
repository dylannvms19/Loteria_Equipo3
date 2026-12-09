/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Ensamblador;

import Comunicacion.ComunicacionIniciarPartida;
import DTOS.CartaDTO;
import Dominio.IDominio;
import Griton.Griton;
import Griton.IGriton;
import MVC_IniciarPartida.ControlIniciarPartida;
import MVC_IniciarPartida.ModeloIniciarPartida;
import MVC_IniciarPartida.VistaIniciarPartida;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author josma
 */
public class EnsambladorIniciarPartida {
    private final EnsambladorRed red;
    private final int totalJugadores;
    private IGriton griton;

    public EnsambladorIniciarPartida(EnsambladorRed red, int totalJugadores) {
        if (totalJugadores < 2 || totalJugadores > 4) {
            throw new IllegalArgumentException("La partida es de 2 a 4 jugadores.");
        }
        this.red = red;
        this.totalJugadores = totalJugadores;
    }

    public VistaIniciarPartida abrir() {
        final int id = red.getIdLocal();
        final boolean anfitrion = id == 1;

        List<IDominio.Participante> participantes = new ArrayList<>();
        for (int i = 1; i <= totalJugadores; i++) {
            participantes.add(new IDominio.Participante(i, "Jugador " + i));
        }
        IDominio dominio = IDominio.crearParaSeleccion(participantes, anfitrion);

        if (anfitrion) {
            // La conexión del gritón con la pantalla de Jugar  la hace ese caso de uso
            // aquí solo dejamos constancia de cada carta en la consola
            griton = new Griton(dominio, () -> {
                CartaDTO carta = dominio.getEstado().getCartaActual();
                System.out.println("Gritón: " + (carta == null ? "sin carta" : carta.getId() + " " + carta.getNombre()));
            });
        }

        ComunicacionIniciarPartida comunicacion = new ComunicacionIniciarPartida(red.getMensajeria());
        ModeloIniciarPartida modelo = new ModeloIniciarPartida(dominio, comunicacion, id, anfitrion, griton);
        ControlIniciarPartida control = new ControlIniciarPartida(modelo);
        VistaIniciarPartida vista = new VistaIniciarPartida(control, "Jugador " + id + (anfitrion ? " (anfitrión)" : ""));
        modelo.attach(vista);

        vista.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                // Deja de escuchar a Mensajería (detach está en IMensajeria)
                red.getMensajeria().detach(comunicacion);
                if (griton != null) {
                    griton.detener();
                }
                new Thread(red::close, "cierre-red").start();
            }
        });
        vista.setLocation(20 + (id - 1) * 60, 20 + (id - 1) * 60);
        vista.setVisible(true);
        return vista;
    }

    //Lo que hace el caso de uso anterior para arrancar el CU4 en todos los pares
    public void iniciarSeleccion() {
        red.getMensajeria().enviar();
    }
}
