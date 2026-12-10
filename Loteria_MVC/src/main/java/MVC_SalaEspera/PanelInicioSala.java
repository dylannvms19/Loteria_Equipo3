package MVC_SalaEspera;

import DTOS.JugadorDTO;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class PanelInicioSala extends JPanel implements IVista {
    private static final Color CREMA = new Color(248, 233, 203);
    private final JLabel aviso = new JLabel("Esperando confirmaciones…");
    private final JButton solicitar = boton("Solicitar inicio", new Color(29, 108, 112));
    private final JButton aceptar = boton("Aceptar", new Color(93, 175, 20));
    private final JButton rechazar = boton("Rechazar", new Color(222, 30, 34));
    private final JTextArea mensaje = new JTextArea(2, 20);
    private final JPanel fondo = new JPanel(new GridBagLayout()) {
        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(new Color(248, 233, 203, 155));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    };

    public PanelInicioSala(ControlSalaEspera control) {
        setBackground(CREMA);
        add(aviso);
        add(solicitar);
        solicitar.addActionListener(e -> control.solicitarInicio());
        aceptar.addActionListener(e -> control.responderInicio(true));
        rechazar.addActionListener(e -> control.responderInicio(false));

        JPanel tarjeta = new JPanel(new BorderLayout(0, 24));
        tarjeta.setBackground(new Color(255, 252, 246));
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 1, 1, 1, new Color(214, 148, 36)),
                new EmptyBorder(18, 22, 18, 22)));
        mensaje.setEditable(false);
        mensaje.setFocusable(false);
        mensaje.setOpaque(false);
        mensaje.setLineWrap(true);
        mensaje.setWrapStyleWord(true);
        mensaje.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        mensaje.setForeground(new Color(52, 44, 38));
        tarjeta.add(mensaje, BorderLayout.CENTER);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        acciones.setOpaque(false);
        acciones.add(aceptar);
        acciones.add(rechazar);
        tarjeta.add(acciones, BorderLayout.SOUTH);
        fondo.setOpaque(false);
        fondo.addMouseListener(new MouseAdapter() {});
        fondo.add(tarjeta);
        fondo.setFocusCycleRoot(true);
        setVisible(false);
    }

    private static JButton boton(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setOpaque(true);
        boton.setBorder(new EmptyBorder(9, 16, 9, 16));
        boton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        return boton;
    }

    @Override
    public void update(IModelo consulta) {
        List<JugadorDTO> jugadores = consulta.getJugadores();
        JugadorDTO local = consulta.getJugadorLocal();
        boolean disponible = local != null && jugadores.size() >= 2 && jugadores.size() < 4;
        setVisible(disponible);
        List<JugadorDTO> confirmados = jugadores.stream().filter(JugadorDTO::isConfirmarInicio).toList();
        boolean propuesta = !confirmados.isEmpty();
        solicitar.setVisible(!propuesta);
        aviso.setVisible(propuesta && disponible && local.isConfirmarInicio());

        JRootPane raiz = getRootPane();
        if (raiz == null) return;
        if (disponible && propuesta && !local.isConfirmarInicio()) {
            if (!fondo.isShowing()) {
                mensaje.setText(confirmados.size() == 1
                        ? confirmados.getFirst().getNombre() + " ha propuesto iniciar la partida"
                        : "Se ha propuesto iniciar la partida");
                raiz.setGlassPane(fondo);
                fondo.setVisible(true);
                aceptar.requestFocusInWindow();
            }
        } else if (raiz.getGlassPane() == fondo && fondo.isVisible()) {
            fondo.setVisible(false);
            solicitar.requestFocusInWindow();
        }
    }
}
