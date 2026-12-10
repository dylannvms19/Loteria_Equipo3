package MVC_SolicitarUnirse;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Clase base abstracta para las vistas de CU2.
 * Concentra el único punto de contacto con ControlUnirse, IVistaUnirse e IModeloUnirse,
 * además de la identidad visual compartida del storyboard (LA LOTERÍA - SALA DE ESPERA).
 */
public abstract class VistaUnirseBase extends JFrame implements IVistaUnirse {

    protected static final Color CREMA = new Color(248, 233, 203);
    protected static final Color PAPEL = new Color(255, 252, 245);
    protected static final Color ROJO = new Color(162, 55, 56);
    protected static final Color VERDE_TEAL = new Color(29, 108, 112);
    protected static final Color VERDE_ACEPTAR = new Color(82, 208, 23);
    protected static final Color ROJO_RECHAZAR = new Color(229, 37, 33);
    protected static final Color DORADO = new Color(214, 148, 36);

    protected final ControlUnirse control;

    protected VistaUnirseBase(ControlUnirse control, String titulo) {
        super(titulo);
        if (control == null) {
            throw new IllegalArgumentException("La vista requiere un ControlUnirse.");
        }
        this.control = control;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    /** Crea el lienzo base con cabecera roja y papel picado igual al storyboard. */
    protected JPanel crearLienzoLoteria(JPanel contenidoCentral) {
        JPanel fondo = new JPanel(new BorderLayout());
        fondo.setBackground(CREMA);

        JLabel cabecera = new JLabel("  LA LOTERÍA - SALA DE ESPERA");
        cabecera.setOpaque(true);
        cabecera.setForeground(Color.WHITE);
        cabecera.setBackground(ROJO);
        cabecera.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        cabecera.setBorder(new EmptyBorder(10, 12, 10, 12));
        fondo.add(cabecera, BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Color[] colores = {Color.ORANGE, VERDE_TEAL, ROJO, new Color(208, 68, 135)};
                for (int x = 0; x < getWidth(); x += 32) {
                    g.setColor(colores[(x / 32) % colores.length]);
                    g.fillPolygon(new int[]{x, x + 16, x + 32}, new int[]{0, 22, 0}, 3);
                }
            }
        };
        centro.setBackground(CREMA);
        centro.setBorder(new EmptyBorder(32, 24, 24, 24));
        centro.add(contenidoCentral);
        fondo.add(centro, BorderLayout.CENTER);
        return fondo;
    }

    /** Tarjeta blanca con borde superior dorado igual al storyboard. */
    protected JPanel crearTarjeta() {
        JPanel tarjeta = new JPanel(new BorderLayout(10, 10));
        tarjeta.setBackground(PAPEL);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 1, 2, 1, DORADO),
                new EmptyBorder(16, 20, 16, 20)));
        return tarjeta;
    }

    /** Insignia circular con la letra del avatar (A, B, C, D). */
    protected JPanel crearAvatarCircular(String letra) {
        String inicial = (letra == null || letra.isBlank()) ? "J" : letra.substring(0, 1).toUpperCase();
        JPanel circulo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(221, 232, 230));
                g2.fillOval(4, 4, getWidth() - 8, getHeight() - 8);
                g2.setColor(VERDE_TEAL);
                g2.drawOval(4, 4, getWidth() - 8, getHeight() - 8);
                g2.setColor(Color.BLACK);
                g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
                int w = g2.getFontMetrics().stringWidth(inicial);
                int h = g2.getFontMetrics().getAscent();
                g2.drawString(inicial, (getWidth() - w) / 2, (getHeight() + h) / 2 - 4);
                g2.dispose();
            }
        };
        circulo.setOpaque(false);
        circulo.setPreferredSize(new Dimension(78, 78));
        circulo.setMaximumSize(new Dimension(78, 78));
        return circulo;
    }

    protected JButton crearBoton(String texto, Color fondo) {
        JButton btn = new JButton(texto);
        btn.setBackground(fondo);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 18, 9, 18));
        return btn;
    }

    @Override
    public abstract void update(IModeloUnirse consulta);
}
