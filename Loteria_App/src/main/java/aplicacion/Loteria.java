package aplicacion;

import Ensamblador.EnsambladorRed;
import Ensamblador.EnsambladorRegistro;
import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class Loteria {
    public static void main(String[] args) {
        Thread.ofPlatform().name("arranque-registro").daemon(false).start(() -> {
            try {
                var red = EnsambladorRed.paraRegistro(ArranqueDirectorio.conectar());
                SwingUtilities.invokeLater(() -> {
                    try {
                        EnsambladorRegistro.abrir(red);
                    } catch (RuntimeException e) {
                        mostrarError(e);
                    }
                });
            } catch (IOException | RuntimeException e) {
                SwingUtilities.invokeLater(() -> mostrarError(e));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                SwingUtilities.invokeLater(() -> mostrarError(e));
            }
        });
    }

    private static void mostrarError(Exception causa) {
        JOptionPane.showMessageDialog(null, causa.getMessage(), "Registro", JOptionPane.ERROR_MESSAGE);
    }
}
