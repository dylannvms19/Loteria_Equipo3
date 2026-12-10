package MVC_SalaEspera;

import DTOS.JugadorDTO;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Acciones del CU3 para la pantalla compartida con las solicitudes de ingreso. */
public final class PanelInicioSala extends JPanel implements IVista {
    private final JLabel aviso = new JLabel();
    private final JButton solicitar = new JButton("Solicitar inicio");
    private final JButton aceptar = new JButton("Aceptar inicio");
    private final JButton rechazar = new JButton("Rechazar inicio");

    public PanelInicioSala(ControlSalaEspera control) {
        add(aviso);
        add(solicitar);
        add(aceptar);
        add(rechazar);
        solicitar.addActionListener(e -> control.solicitarInicio());
        aceptar.addActionListener(e -> control.responderInicio(true));
        rechazar.addActionListener(e -> control.responderInicio(false));
        setVisible(false);
    }

    @Override
    public void update(IModelo consulta) {
        List<JugadorDTO> jugadores = consulta.getJugadores();
        JugadorDTO local = consulta.getJugadorLocal();
        boolean disponible = local != null && jugadores.size() >= 2 && jugadores.size() < 4;
        setVisible(disponible);
        if (!disponible) return;

        boolean propuesta = jugadores.stream().anyMatch(JugadorDTO::isConfirmarInicio);
        boolean faltaResponder = propuesta && !local.isConfirmarInicio();
        solicitar.setVisible(!propuesta);
        aceptar.setVisible(faltaResponder);
        rechazar.setVisible(faltaResponder);
        aviso.setText(faltaResponder ? "¿Quieres iniciar la partida?"
                : propuesta ? "Esperando confirmaciones…" : "");
    }
}
