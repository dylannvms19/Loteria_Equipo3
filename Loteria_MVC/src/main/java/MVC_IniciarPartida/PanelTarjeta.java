/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MVC_IniciarPartida;

import DTOS.CartaDTO;
import DTOS.TarjetaDTO;
import java.awt.Dimension;
import java.util.List;
import java.awt.*;
import java.awt.geom.AffineTransform;
import javax.swing.*;

/**
 * Panel de la Tarjeta que se pinta como ocupado cuando se selecciona
 * @author josma
 */
public class PanelTarjeta extends JPanel {
    private static final int CARTA_ANCHO = 44;
    private static final int CARTA_ALTO = 62;
    private static final int SEPARACION = 4;
    private static final int MARCO = 8;
    private static final int ANCHO = 4 * CARTA_ANCHO + 3 * SEPARACION + 2 * MARCO;
    private static final int ALTO = 4 * CARTA_ALTO + 3 * SEPARACION + 2 * MARCO;
    // Espacio inferior para la cinta "TU TARJETA"
    private static final int ESPACIO_CINTA = 12;

    private TarjetaDTO tarjeta;
    private boolean propia;

    PanelTarjeta() {
        setOpaque(false);
        setPreferredSize(new Dimension(ANCHO + 6, ALTO + ESPACIO_CINTA));
        setMinimumSize(getPreferredSize());
    }

    void mostrar(TarjetaDTO tarjeta, boolean propia) {
        this.tarjeta = tarjeta;
        this.propia = propia;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilo.suavizar(g);
        int ancho = ANCHO;
        int alto = ALTO;
        int x0 = (getWidth() - ancho) / 2;
        int y0 = (getHeight() - alto - ESPACIO_CINTA) / 2;

        // Sombra y marco de cartón.
        g2.setColor(new Color(0, 0, 0, 40));
        g2.fillRoundRect(x0 + 3, y0 + 4, ancho, alto, 12, 12);
        g2.setColor(new Color(236, 219, 180));
        g2.fillRoundRect(x0, y0, ancho, alto, 12, 12);
        g2.setColor(propia ? Estilo.LISTO : Estilo.DORADO_OSCURO);
        g2.setStroke(new java.awt.BasicStroke(propia ? 3f : 1.5f));
        g2.drawRoundRect(x0, y0, ancho - 1, alto - 1, 12, 12);

        if (tarjeta != null) {
            List<CartaDTO> cartas = tarjeta.getCartas();
            for (int i = 0; i < 16 && i < cartas.size(); i++) {
                int fila = i / 4;
                int columna = i % 4;
                CartaVista.dibujar(g2, cartas.get(i),
                        x0 + MARCO + columna * (CARTA_ANCHO + SEPARACION),
                        y0 + MARCO + fila * (CARTA_ALTO + SEPARACION), CARTA_ANCHO, CARTA_ALTO);
            }
            if (tarjeta.isOcupada() && !propia) {
                sello(g2, x0, y0, ancho, alto, "OCUPADA", Estilo.ROJO);
            } else if (propia) {
                cinta(g2, x0, y0, ancho, alto);
            }
        }
        g2.dispose();
    }

    /** Cinta verde bajo la tarjeta apartada; no tapa las cartas. */
    private void cinta(Graphics2D g2, int x0, int y0, int ancho, int alto) {
        String texto = "TU TARJETA";
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(texto) + 16;
        int h = fm.getHeight() + 2;
        int sx = x0 + (ancho - w) / 2;
        int sy = y0 + alto - h / 2;
        g2.setColor(Estilo.LISTO);
        g2.fillRoundRect(sx, sy, w, h, 8, 8);
        g2.setColor(Color.WHITE);
        g2.drawString(texto, sx + 8, sy + fm.getAscent() + 1);
    }
    //Este metodo lo que hace es literal pintar un sello que dice APARTADA en la tarjeta
    //por encima, como las tarjetas de embargado del monopoli
    private void sello(Graphics2D g2, int x0, int y0, int ancho, int alto, String texto, Color color) {
        g2.setColor(new Color(60, 50, 40, 110));
        g2.fillRoundRect(x0, y0, ancho, alto, 12, 12);
        AffineTransform original = g2.getTransform();
        g2.rotate(Math.toRadians(-18), x0 + ancho / 2.0, y0 + alto / 2.0);
        g2.setFont(new Font("SansSerif", Font.BOLD, 22));
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(texto) + 20;
        int h = fm.getHeight() + 6;
        int sx = x0 + (ancho - w) / 2;
        int sy = y0 + (alto - h) / 2;
        g2.setColor(new Color(255, 250, 240, 230));
        g2.fillRoundRect(sx, sy, w, h, 8, 8);
        g2.setColor(color);
        g2.setStroke(new java.awt.BasicStroke(3f));
        g2.drawRoundRect(sx, sy, w, h, 8, 8);
        g2.drawString(texto, sx + 10, sy + fm.getAscent() + 3);
        g2.setTransform(original);
    }
}
