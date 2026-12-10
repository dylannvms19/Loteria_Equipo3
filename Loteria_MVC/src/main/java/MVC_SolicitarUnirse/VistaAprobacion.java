package MVC_SolicitarUnirse;

import DTOS.JugadorDTO;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

/** Vista del jugador anfitrión para aprobar o rechazar solicitudes de ingreso (CU2) con estética del storyboard. */
public class VistaAprobacion extends VistaUnirseBase {

    private final JLabel lblAviso = new JLabel("Sala abierta en espera de solicitudes...", SwingConstants.CENTER);
    private final DefaultListModel<String> listaJugadores = new DefaultListModel<>();
    private final JPanel panelPendientes = new JPanel();

    public VistaAprobacion(ControlUnirse control, String nombreAnfitrion, String avatar) {
        super(control, "La Lotería · Sala de Espera (Anfitrión)");
        construirInterfaz(nombreAnfitrion, avatar);
    }

    public VistaAprobacion(ControlUnirse control, String nombreAnfitrion) {
        this(control, nombreAnfitrion, nombreAnfitrion);
    }

    private void construirInterfaz(String nombreAnfitrion, String avatar) {
        setSize(680, 500);

        JPanel tarjeta = crearTarjeta();
        tarjeta.setPreferredSize(new Dimension(580, 380));

        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));

        JPanel circulo = crearAvatarCircular(avatar);
        circulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel lblTitulo = new JLabel("Anfitrión: " + nombreAnfitrion);
        lblTitulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblAviso.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        lblAviso.setForeground(ROJO);
        lblAviso.setAlignmentX(Component.CENTER_ALIGNMENT);

        encabezado.add(circulo);
        encabezado.add(Box.createVerticalStrut(4));
        encabezado.add(lblTitulo);
        encabezado.add(Box.createVerticalStrut(4));
        encabezado.add(lblAviso);

        JList<String> jList = new JList<>(listaJugadores);
        jList.setBackground(PAPEL);
        JScrollPane izq = new JScrollPane(jList);
        izq.setBorder(BorderFactory.createTitledBorder("Jugadores en sala (máx. 4)"));

        panelPendientes.setLayout(new BoxLayout(panelPendientes, BoxLayout.Y_AXIS));
        panelPendientes.setBackground(PAPEL);
        JScrollPane der = new JScrollPane(panelPendientes);
        der.setBorder(BorderFactory.createTitledBorder("Solicitudes pendientes"));

        JPanel centro = new JPanel(new GridLayout(1, 2, 12, 0));
        centro.setOpaque(false);
        centro.add(izq);
        centro.add(der);

        JButton btnSalir = crearBoton("Salir", VERDE_TEAL);
        btnSalir.addActionListener(e -> dispose());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pie.setOpaque(false);
        pie.add(btnSalir);

        tarjeta.add(encabezado, BorderLayout.NORTH);
        tarjeta.add(centro, BorderLayout.CENTER);
        tarjeta.add(pie, BorderLayout.SOUTH);

        setContentPane(crearLienzoLoteria(tarjeta));
    }

    public void aprobar(int idJugador) {
        control.aprobar(idJugador);
    }

    public void rechazar(int idJugador) {
        control.rechazar(idJugador);
    }

    @Override
    public void update(IModeloUnirse consulta) {
        if (consulta == null) {
            return;
        }
        lblAviso.setText(consulta.getAviso() == null ? "" : consulta.getAviso());

        listaJugadores.clear();
        for (JugadorDTO j : consulta.getJugadores()) {
            listaJugadores.addElement("#" + j.getId() + " — " + j.getNombre()
                    + (j.getAvatar() != null ? " [" + j.getAvatar() + "]" : ""));
        }

        panelPendientes.removeAll();
        List<JugadorDTO> pendientes = consulta.getSolicitudesPendientes();
        if (pendientes.isEmpty()) {
            JLabel vacio = new JLabel("Sin solicitudes pendientes.");
            vacio.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
            panelPendientes.add(vacio);
        } else {
            for (JugadorDTO sol : pendientes) {
                JPanel card = new JPanel(new BorderLayout(6, 6));
                card.setBackground(PAPEL);
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(2, 1, 1, 1, DORADO),
                        BorderFactory.createEmptyBorder(8, 8, 8, 8)));
                JLabel lbl = new JLabel(sol.getNombre() + " ha solicitado unirse", SwingConstants.CENTER);
                lbl.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));

                JPanel acc = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
                acc.setOpaque(false);
                JButton btnOk = crearBoton("Aceptar", VERDE_ACEPTAR);
                btnOk.addActionListener(e -> aprobar(sol.getId()));
                JButton btnNo = crearBoton("Rechazar", ROJO_RECHAZAR);
                btnNo.addActionListener(e -> rechazar(sol.getId()));
                acc.add(btnOk);
                acc.add(btnNo);

                card.add(lbl, BorderLayout.NORTH);
                card.add(acc, BorderLayout.SOUTH);
                card.setMaximumSize(new Dimension(260, 88));
                panelPendientes.add(card);
                panelPendientes.add(Box.createVerticalStrut(6));
            }
        }
        panelPendientes.revalidate();
        panelPendientes.repaint();
    }
}
