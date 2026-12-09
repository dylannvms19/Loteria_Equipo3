/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MVC_IniciarPartida;

import DTOS.JugadorDTO;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 * Panel derecho de los jugadores
 * @author josma
 */
public class PanelJugadoresIniciar extends JPanel{
     private static final int RENGLON = 64;
    private static final int DIAMETRO = 46;
    private List<JugadorDTO> jugadores = new ArrayList<>();

    PanelJugadoresIniciar() {
        setOpaque(false);
        setPreferredSize(new Dimension(260, 3 * RENGLON));
    }

    void mostrar(List<JugadorDTO> jugadores) {
        this.jugadores = new ArrayList<>(jugadores);
        setPreferredSize(new Dimension(260, Math.max(1, jugadores.size()) * RENGLON));
        StringBuilder descripcion = new StringBuilder("Jugadores: ");
        for (JugadorDTO j : jugadores) {
            descripcion.append(j.getNombre()).append(listo(j) ? " listo; " : " escogiendo; ");
        }
        getAccessibleContext().setAccessibleDescription(descripcion.toString());
        revalidate();
        repaint();
    }

    static boolean listo(JugadorDTO jugador) {
        return jugador.getCartasTabla() != null && !jugador.getCartasTabla().isEmpty();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilo.suavizar(g);
        int x = 20;
        for (int i = 0; i < jugadores.size(); i++) {
            JugadorDTO jugador = jugadores.get(i);
            int y = i * RENGLON + 6;
            // Avatar dorado con la letra del jugador (A = jugador 1, B = jugador 2, ...).
            g2.setColor(Estilo.DORADO);
            g2.fillOval(x, y, DIAMETRO, DIAMETRO);
            g2.setColor(Estilo.DORADO_OSCURO);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(x, y, DIAMETRO, DIAMETRO);
            g2.setColor(Estilo.TEXTO);
            g2.setFont(new Font("SansSerif", Font.BOLD, 22));
            FontMetrics fm = g2.getFontMetrics();
            String letra = String.valueOf((char) ('A' + Math.max(0, jugador.getId() - 1) % 26));
            g2.drawString(letra, x + (DIAMETRO - fm.stringWidth(letra)) / 2,
                    y + (DIAMETRO + fm.getAscent() - fm.getDescent()) / 2);

            // Indicador de estado.
            boolean listo = listo(jugador);
            g2.setColor(listo ? Estilo.LISTO : Estilo.PENDIENTE);
            g2.fillOval(x + DIAMETRO - 12, y - 2, 14, 14);
            g2.setColor(Estilo.FONDO);
            g2.drawOval(x + DIAMETRO - 12, y - 2, 14, 14);

            g2.setColor(Estilo.TEXTO);
            g2.setFont(Estilo.NORMAL);
            g2.drawString(jugador.getNombre(), x + DIAMETRO + 18, y + DIAMETRO / 2 - 2);
            g2.setFont(Estilo.PEQUENA);
            g2.setColor(listo ? Estilo.LISTO : Estilo.TEXTO_SUAVE);
            g2.drawString(listo ? "Listo" : "Escogiendo tarjeta...", x + DIAMETRO + 18, y + DIAMETRO / 2 + 14);
        }
        g2.dispose();
    }
}
