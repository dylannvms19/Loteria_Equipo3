package MVC_SalaEspera;

import DTOS.JugadorDTO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.WindowConstants;

/**
 *
 * @author diego
 */
public final class VistaSalaEspera extends JFrame implements IVista {

    private final ControlSalaEspera controlSalaEspera;
    private final PanelConfirmacion panelConfirmacion;
    private boolean inicioConfirmado;
    private final DefaultListModel<String> participantes = new DefaultListModel<>();

    public VistaSalaEspera(ControlSalaEspera controlSalaEspera) {
        this.controlSalaEspera = controlSalaEspera;
        panelConfirmacion = new PanelConfirmacion(this);

        initComponents();
        listaParticipantes.setModel(participantes);
        lblInicial.setText("Jugadores en la sala");
        btnSalir.addActionListener(evento -> salirSala());
        btnSolicitarInicio.addActionListener(evento -> solicitarInicio());
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent evento) {
                salirSala();
            }
        });
        pack();
    }

    public void solicitarInicio() {
        controlSalaEspera.solicitarInicio();
    }

    public void responderInicio(boolean respuesta) {
        controlSalaEspera.responderInicio(respuesta);
    }

    public void salirSala() {
        responderInicio(false);
        cerrar();
    }

    @Override
    public void update(IModelo consulta) {
        if (!isDisplayable()) {
            return;
        }
        JugadorDTO jugadorLocal = consulta.getJugadorLocal();
        List<JugadorDTO> jugadores = consulta.getJugadores();
        int confirmados = 0;
        String nombreConfirmado = "";
        for (JugadorDTO jugador : jugadores) {
            if (jugador.isConfirmarInicio()) {
                confirmados++;
                nombreConfirmado = jugador.getNombre();
            }
        }
        setTitle("Lotería - Sala de espera - " + jugadorLocal.getNombre());
        participantes.clear();
        for (JugadorDTO jugador : jugadores) {
            String nombre = jugador.getNombre();
            if (jugador.getId() == jugadorLocal.getId()) {
                nombre += " (tú)";
            }
            if (confirmados > 0) {
                nombre += jugador.isConfirmarInicio() ? " — Confirmó" : " — Pendiente";
            }
            participantes.addElement(nombre);
        }

        if (confirmados > 0 && confirmados == jugadores.size()) {
            controlSalaEspera.cerrar();
            inicioConfirmado = true;
            cerrar();
        } else if (confirmados == 0) {
            restaurarSala();
        } else {
            btnSolicitarInicio.setEnabled(false);
            lblInicial.setText("Esperando confirmaciones…");
            if (jugadorLocal.isConfirmarInicio()) {
                panelConfirmacion.ocultarPanel();
            } else {
                mostrarPropuestaInicio(confirmados == 1 ? nombreConfirmado : "");
            }
        }
    }

    public void mostrarPropuestaInicio(String nombreJugador) {
        panelConfirmacion.mostrarPropuesta(nombreJugador);
    }

    public void restaurarSala() {
        panelConfirmacion.ocultarPanel();
        lblInicial.setText("Jugadores en la sala");
        // Integración: el CU2 llega aquí con la sala llena, así que también se permite con 4.
        btnSolicitarInicio.setEnabled(participantes.size() >= 2 && participantes.size() <= 4);
    }

    public boolean isInicioConfirmado() {
        return inicioConfirmado;
    }

    public void cerrar() {
        panelConfirmacion.ocultarPanel();
        dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        contenido = new JPanel();
        lblInicial = new JLabel();
        lista = new JScrollPane();
        listaParticipantes = new JList<>();
        acciones = new JPanel();
        btnSalir = new JButton();
        btnSolicitarInicio = new JButton();

        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("Lotería · Sala de espera");
        contenido.setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));
        contenido.setLayout(new BorderLayout(0, 12));
        contenido.add(lblInicial, BorderLayout.NORTH);
        lista.setPreferredSize(new Dimension(340, 140));
        lista.setViewportView(listaParticipantes);
        contenido.add(lista, BorderLayout.CENTER);
        acciones.setLayout(new FlowLayout(FlowLayout.TRAILING));
        btnSalir.setText("Salir");
        acciones.add(btnSalir);
        btnSolicitarInicio.setText("Solicitar inicio");
        acciones.add(btnSolicitarInicio);
        contenido.add(acciones, BorderLayout.SOUTH);
        getContentPane().add(contenido, BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JPanel acciones;
    private JButton btnSalir;
    private JButton btnSolicitarInicio;
    private JPanel contenido;
    private JScrollPane lista;
    private JList<String> listaParticipantes;
    private JLabel lblInicial;
    // End of variables declaration//GEN-END:variables
}
