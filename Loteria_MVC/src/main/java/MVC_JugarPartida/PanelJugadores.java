/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MVC_JugarPartida;
import DTOS.JugadorDTO;
import DTOS.CartaDTO;
import java.awt.*;
import java.util.List;
import javax.swing.*;
/**
 * Muestra miniaturas de los demás jugadores con sus marcas y puntajes.
 * @author ori
 */
public class PanelJugadores extends JPanel{

    public PanelJugadores() {
        setLayout(new FlowLayout(FlowLayout.LEFT));
        setBorder(BorderFactory.createTitledBorder("Otros jugadores — tableros de solo lectura"));
    }

    public void mostrarJugadores(List<JugadorDTO> jugadores) {
        removeAll();
        for (JugadorDTO jugador : jugadores) {
            JPanel resumen = new JPanel(new BorderLayout(6, 2));
            JPanel perfil = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            perfil.add(presentacion.AvatarVista.etiqueta(jugador.getAvatar()));
            perfil.add(new JLabel(jugador.getNombre() + " | " + jugador.getPuntaje() + " puntos" + (jugador.isActivo() ? "" : " (salió)")));
            resumen.add(perfil, BorderLayout.NORTH);
            JPanel miniatura = new JPanel(new GridLayout(4, 4, 2, 2));
            List<CartaDTO> cartas = jugador.getCartasTabla();
            boolean[] marcas = jugador.getCasillasMarcadas();
            for (int i = 0; i < cartas.size(); i++) {
                JLabel casilla = new JLabel(String.valueOf(cartas.get(i).getId()), SwingConstants.CENTER);
                casilla.setOpaque(true);
                casilla.setBackground(marcas[i] ? new Color(183, 220, 178) : new Color(255, 248, 221));
                casilla.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                casilla.setToolTipText(cartas.get(i).getNombre() + (marcas[i] ? " (marcada)" : ""));
                miniatura.add(casilla);
            }
            miniatura.setPreferredSize(new Dimension(160, 100));
            resumen.add(miniatura, BorderLayout.CENTER);
            add(resumen);
        }
        revalidate();
        repaint();
    }
}
