package MVC_SolicitarUnirse;

import DTOS.EstadoUnion;
import DTOS.JugadorDTO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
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

/** Vista del jugador invitado para solicitar unirse a la partida (CU2) con estética del storyboard. */
public class VistaUnirse extends VistaUnirseBase {

    private final JLabel lblEstado = new JLabel("Estado: Sin solicitar", SwingConstants.CENTER);
    private final JLabel lblAviso = new JLabel("Presiona «Solicitar unirse» para enviar tu solicitud.", SwingConstants.CENTER);
    private final JButton btnSolicitar = crearBoton("Solicitar unirse", VERDE_TEAL);
    private final JButton btnSalir = crearBoton("Salir", new Color(46, 125, 128));
    private final DefaultListModel<JugadorDTO> listaJugadores = new DefaultListModel<>();

    public VistaUnirse(ControlUnirse control, String nombreJugador, String avatar) {
        super(control, "La Lotería · Sala de Espera (Invitado)");
        construirInterfaz(nombreJugador, avatar);
    }

    public VistaUnirse(ControlUnirse control, String nombreJugador) {
        this(control, nombreJugador, nombreJugador);
    }

    private void construirInterfaz(String nombreJugador, String avatar) {
        setSize(540, 560);
        setMinimumSize(new Dimension(460, 500));

        JPanel tarjeta = crearTarjeta();
        tarjeta.setPreferredSize(new Dimension(440, 430));

        JPanel perfil = new JPanel();
        perfil.setOpaque(false);
        perfil.setLayout(new BoxLayout(perfil, BoxLayout.Y_AXIS));

        JPanel circulo = crearAvatarCircular(avatar);
        circulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel lblNombre = new JLabel(nombreJugador);
        lblNombre.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        lblNombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblEstado.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        lblEstado.setForeground(ROJO);
        lblEstado.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblAviso.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        lblAviso.setAlignmentX(Component.CENTER_ALIGNMENT);

        perfil.add(circulo);
        perfil.add(Box.createVerticalStrut(6));
        perfil.add(lblNombre);
        perfil.add(Box.createVerticalStrut(4));
        perfil.add(lblEstado);
        perfil.add(Box.createVerticalStrut(2));
        perfil.add(lblAviso);

        JList<JugadorDTO> jList = crearListaJugadores(listaJugadores);
        JScrollPane scroll = crearScrollJugadores(jList, "Jugadores admitidos en la sala");
        scroll.setPreferredSize(new Dimension(340, 140));
        scroll.setMinimumSize(new Dimension(300, 110));

        btnSolicitar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSolicitar.setMaximumSize(new Dimension(220, 38));
        btnSolicitar.addActionListener(e -> solicitarUnirse());

        btnSalir.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSalir.setMaximumSize(new Dimension(220, 36));
        btnSalir.addActionListener(e -> dispose());

        JPanel botones = new JPanel();
        botones.setOpaque(false);
        botones.setLayout(new BoxLayout(botones, BoxLayout.Y_AXIS));
        botones.add(btnSolicitar);
        botones.add(Box.createVerticalStrut(8));
        botones.add(btnSalir);

        tarjeta.add(perfil, BorderLayout.NORTH);
        tarjeta.add(scroll, BorderLayout.CENTER);
        tarjeta.add(botones, BorderLayout.SOUTH);

        setContentPane(crearLienzoLoteria(tarjeta));
    }

    public void solicitarUnirse() {
        control.solicitarUnirse();
    }

    @Override
    public void update(IModeloUnirse consulta) {
        if (consulta == null) {
            return;
        }
        EstadoUnion estado = consulta.getEstado();
        lblEstado.setText("Estado: " + formatearEstado(estado));
        lblAviso.setText(consulta.getAviso() == null ? "" : consulta.getAviso());

        if (estado == EstadoUnion.ESPERANDO) {
            btnSolicitar.setText("Esperando aprobación...");
            btnSolicitar.setEnabled(false);
        } else if (estado == EstadoUnion.APROBADA) {
            btnSolicitar.setText("Ingreso aprobado (" + consulta.getJugadores().size() + "/4)");
            btnSolicitar.setEnabled(false);
        } else {
            btnSolicitar.setText("Solicitar unirse");
            btnSolicitar.setEnabled(estado == EstadoUnion.SIN_SOLICITAR || estado == EstadoUnion.RECHAZADA);
        }

        listaJugadores.clear();
        for (JugadorDTO j : consulta.getJugadores()) {
            listaJugadores.addElement(j);
        }
    }

    private static String formatearEstado(EstadoUnion estado) {
        if (estado == null) {
            return "Sin solicitar";
        }
        return switch (estado) {
            case SIN_SOLICITAR -> "Sin solicitar";
            case ESPERANDO -> "Esperando";
            case APROBADA -> "Aprobada";
            case RECHAZADA -> "Rechazada";
            case PARTIDA_LLENA -> "Partida llena";
            case PARTIDA_INICIADA -> "Partida iniciada";
        };
    }
}
