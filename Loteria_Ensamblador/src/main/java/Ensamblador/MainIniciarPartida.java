/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package Ensamblador;

import Directorio.DireccionPar;
import javax.swing.*;

/**
 *
 * @author josma
 */
public class MainIniciarPartida {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            EnsambladorRed creada = null;
            try {
                int total = args.length > 1 ? Integer.parseInt(args[1]) : preguntar("¿Cuántos jugadores hay en la partida?",
                        new String[]{"2", "3", "4"});
                if (total < 0) {
                    return;
                }
                int id = args.length > 0 ? Integer.parseInt(args[0]) : preguntar("¿Qué jugador abre esta ejecución?",
                        opcionesJugador(total));
                if (id < 0) {
                    return;
                }
                if (total < 2 || total > 4 || id < 1 || id > total) {
                    throw new IllegalArgumentException("Usa de 2 a 4 jugadores y un id entre 1 y el total.");
                }
                creada = new EnsambladorRed(new DireccionPar(id, "127.0.0.1", 6000 + id));
                final EnsambladorRed red = creada;
                for (int otro = 1; otro <= total; otro++) {
                    if (otro != id) {
                        red.getDirectorio().agregar(new DireccionPar(otro, "127.0.0.1", 6000 + otro));
                    }
                }
                red.iniciar();
                Runtime.getRuntime().addShutdownHook(new Thread(red::close));

                EnsambladorIniciarPartida cu4 = new EnsambladorIniciarPartida(red, total);
                cu4.abrir();
                if (id == 1) {
                    // Simulación del caso de uso anterior: el anfitrión arranca la selección.
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(null,
                                "Abre las ventanas de los " + total + " jugadores y luego pulsa Aceptar\n"
                                + "para iniciar la selección de tarjetas en todos los pares.",
                                "Caso de uso anterior (simulado)", JOptionPane.INFORMATION_MESSAGE);
                        cu4.iniciarSeleccion();
                    });
                }
            } catch (RuntimeException e) {
                if (creada != null) {
                    creada.close();
                }
                JOptionPane.showMessageDialog(null, e.getMessage(), "No se pudo iniciar", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static String[] opcionesJugador(int total) {
        String[] opciones = new String[total];
        for (int i = 1; i <= total; i++) {
            opciones[i - 1] = i + (i == 1 ? " (anfitrión)" : "");
        }
        return opciones;
    }

    /** Regresa el número elegido (primer carácter de la opción) o -1 si se canceló. */
    private static int preguntar(String pregunta, String[] opciones) {
        Object opcion = JOptionPane.showInputDialog(null, pregunta, "Lotería — Iniciar partida",
                JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
        return opcion == null ? -1 : Character.getNumericValue(opcion.toString().charAt(0));
    }
    
}
