/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MVC_IniciarPartida;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.*;
import javax.swing.JPanel;

/**
 *Banderines 
 * @author josma
 */
public class PanelEncabezado extends JPanel{
    private static final int ALTO_FRANJA = 30;
    private static final int ALTO_BANDERIN = 26;

    PanelEncabezado() {
        setOpaque(false);
        setPreferredSize(new Dimension(900, ALTO_FRANJA + ALTO_BANDERIN + 4));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilo.suavizar(g);
        int ancho = getWidth();
        g2.setColor(Estilo.ROJO);
        g2.fillRect(0, 0, ancho, ALTO_FRANJA);

        // Icono que simula una miniloteria
        int x = 10;
        int y = 6;
        g2.setColor(new Color(250, 240, 215));
        g2.fillRoundRect(x, y, 18, 18, 4, 4);
        Color[] mini = {Estilo.BANDERINES[0], Estilo.BANDERINES[2], Estilo.BANDERINES[4], Estilo.BANDERINES[1]};
        for (int i = 0; i < 4; i++) {
            g2.setColor(mini[i]);
            g2.fillRect(x + 2 + (i % 2) * 8, y + 2 + (i / 2) * 8, 6, 6);
        }
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString("LA LOTERÍA", x + 26, (ALTO_FRANJA + fm.getAscent() - fm.getDescent()) / 2);

        // Banderines triangulares
        int base = 34;
        for (int i = 0, bx = 0; bx < ancho; i++, bx += base) {
            Polygon p = new Polygon();
            p.addPoint(bx, ALTO_FRANJA);
            p.addPoint(bx + base, ALTO_FRANJA);
            p.addPoint(bx + base / 2, ALTO_FRANJA + ALTO_BANDERIN);
            g2.setColor(Estilo.BANDERINES[i % Estilo.BANDERINES.length]);
            g2.fillPolygon(p);
        }
        g2.dispose();
    }
}
