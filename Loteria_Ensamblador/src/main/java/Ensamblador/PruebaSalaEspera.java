package Ensamblador;

import DTOS.JugadorDTO;
import Directorio.DireccionPar;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Demo TCP en loopback con dos o tres dominios independientes.
 */
public final class PruebaSalaEspera {

    public static void main(String[] args) {
        int cantidad = 3;
        if (cantidad != 2 && cantidad != 3) {
            throw new IllegalArgumentException("Indica 2 o 3 jugadores.");
        }
        SwingUtilities.invokeLater(() -> abrir(cantidad));
    }

    private static void abrir(int cantidad) {
        List<JugadorDTO> jugadores = new ArrayList<>();
        List<DireccionPar> direcciones = new ArrayList<>();
        List<EnsambladorRed> redes = new ArrayList<>();
        List<JFrame> ventanas = new ArrayList<>();

        try {
            for (int id = 1; id <= cantidad; id++) {
                JugadorDTO jugador = new JugadorDTO();
                jugador.setId(id);
                jugador.setNombre("Jugador " + id);
                jugadores.add(jugador);
                direcciones.add(new DireccionPar(id, "127.0.0.1", 6200 + id));
            }
            for (DireccionPar propia : direcciones) {
                var red = new EnsambladorRed(propia);
                redes.add(red);
                for (DireccionPar otra : direcciones) {
                    if (otra.idPar() != propia.idPar()) {
                        red.getDirectorio().agregar(otra);
                    }
                }
                red.iniciar();
            }
            for (EnsambladorRed red : redes) {
                int x = 20 + (red.getIdLocal() - 1) * 400;
                int y = 375;
                var vista = new EnsambladorSalaEspera(red).abrir(jugadores);
                vista.setLocation(x, y);
                ventanas.add(vista);
            }
        } catch (RuntimeException error) {
            ventanas.forEach(JFrame::dispose);
            redes.forEach(EnsambladorRed::close);
            JOptionPane.showMessageDialog(null, error.getMessage(), "No se pudo abrir la sala",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
