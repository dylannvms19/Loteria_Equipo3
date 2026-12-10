package MVC_SalaEspera;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/**
 *
 * @author diego
 */
public final class PanelConfirmacion extends JPanel {

    private final JDialog ventana;
    private final VistaSalaEspera vista;

    public PanelConfirmacion(VistaSalaEspera vista) {
        this.vista = vista;
        initComponents();
        btnRechazar.addActionListener(evento -> rechazar());
        btnAceptar.addActionListener(evento -> aceptar());

        ventana = new JDialog(vista, "Confirmar inicio", false);
        ventana.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        ventana.setContentPane(this);
    }

    public void mostrarPropuesta(String nombreJugador) {
        lblMensaje.setText(nombreJugador.isEmpty() ? "¿Quieres iniciar el juego?"
                : nombreJugador + " quiere iniciar el juego.");
        ventana.pack();
        if (!ventana.isVisible()) {
            ventana.setLocationRelativeTo(ventana.getOwner());
            ventana.setVisible(true);
        }
    }

    public void aceptar() {
        vista.responderInicio(true);
    }

    public void rechazar() {
        vista.responderInicio(false);
    }

    public void ocultarPanel() {
        ventana.setVisible(false);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblMensaje = new JLabel();
        acciones = new JPanel();
        btnRechazar = new JButton();
        btnAceptar = new JButton();

        setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));
        setLayout(new BorderLayout(0, 16));
        add(lblMensaje, BorderLayout.CENTER);
        acciones.setLayout(new FlowLayout(FlowLayout.TRAILING));
        btnRechazar.setText("Rechazar");
        acciones.add(btnRechazar);
        btnAceptar.setText("Aceptar");
        acciones.add(btnAceptar);
        add(acciones, BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JPanel acciones;
    private JButton btnAceptar;
    private JButton btnRechazar;
    private JLabel lblMensaje;
    // End of variables declaration//GEN-END:variables
}
