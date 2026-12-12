package MVC_SolicitarUnirse;

import DTOS.JugadorDTO;
import DTOS.JugadorDTO.Avatar;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import presentacion.AvatarVista;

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
        centro.setBorder(new EmptyBorder(34, 28, 22, 28));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        centro.add(contenidoCentral, gbc);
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

    /** Crea la insignia de avatar idéntica a la usada en Jugar Partida (AvatarVista), tolerando códigos de prueba. */
    protected JLabel crearInsigniaAvatar(String codigoAvatar) {
        if (codigoAvatar != null) {
            for (Avatar opcion : Avatar.values()) {
                if (opcion.name().equalsIgnoreCase(codigoAvatar.trim())) {
                    JLabel etiqueta = AvatarVista.etiqueta(opcion.name());
                    etiqueta.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
                    etiqueta.setForeground(new Color(52, 44, 38));
                    etiqueta.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(214, 148, 36, 130), 1),
                            new EmptyBorder(3, 8, 3, 8)));
                    return etiqueta;
                }
            }
        }
        String texto = (codigoAvatar == null || codigoAvatar.isBlank()) ? "Jugador" : "Avatar " + codigoAvatar;
        JLabel respaldo = new JLabel(texto);
        respaldo.setOpaque(true);
        respaldo.setBackground(new Color(221, 232, 230));
        respaldo.setForeground(new Color(52, 44, 38));
        respaldo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        respaldo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(214, 148, 36, 130), 1),
                new EmptyBorder(3, 8, 3, 8)));
        return respaldo;
    }

    /** Lista estética de jugadores sin mostrar IDs internos y con insignia de AvatarVista (estilo Jugar Partida). */
    protected JList<JugadorDTO> crearListaJugadores(DefaultListModel<JugadorDTO> modeloLista) {
        JList<JugadorDTO> lista = new JList<>(modeloLista);
        lista.setBackground(PAPEL);
        lista.setFocusable(false);
        lista.setSelectionBackground(PAPEL);
        lista.setSelectionForeground(new Color(52, 44, 38));
        lista.setBorder(new EmptyBorder(4, 4, 4, 4));
        ListCellRenderer<JugadorDTO> renderer = (list, jugador, index, isSelected, cellHasFocus) -> {
            JPanel contenedor = new JPanel(new BorderLayout());
            contenedor.setOpaque(true);
            contenedor.setBackground(PAPEL);
            contenedor.setBorder(new EmptyBorder(3, 4, 3, 4));

            JPanel fila = new JPanel(new BorderLayout(10, 0));
            fila.setOpaque(true);
            fila.setBackground(new Color(251, 244, 228));
            fila.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(225, 194, 138), 1),
                    new EmptyBorder(6, 10, 6, 10)));

            String nombre = (jugador != null && jugador.getNombre() != null) ? jugador.getNombre() : "Jugador";
            String avatar = jugador != null ? jugador.getAvatar() : null;

            JLabel lblNombre = new JLabel(nombre);
            lblNombre.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            lblNombre.setForeground(new Color(52, 44, 38));

            fila.add(crearInsigniaAvatar(avatar), BorderLayout.WEST);
            fila.add(lblNombre, BorderLayout.CENTER);
            contenedor.add(fila, BorderLayout.CENTER);
            return contenedor;
        };
        lista.setCellRenderer(renderer);
        return lista;
    }

    /** Envuelve la lista de jugadores en un JScrollPane con bordes cálidos acordes a la estética de La Lotería. */
    protected JScrollPane crearScrollJugadores(JList<JugadorDTO> lista, String titulo) {
        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBackground(PAPEL);
        scroll.getViewport().setBackground(PAPEL);
        TitledBorder bordeTitulo = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(214, 148, 36), 1),
                " " + titulo + " ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font(Font.SANS_SERIF, Font.BOLD, 12),
                ROJO);
        scroll.setBorder(BorderFactory.createCompoundBorder(bordeTitulo, new EmptyBorder(2, 2, 2, 2)));
        return scroll;
    }

    @Override
    public abstract void update(IModeloUnirse consulta);
}
