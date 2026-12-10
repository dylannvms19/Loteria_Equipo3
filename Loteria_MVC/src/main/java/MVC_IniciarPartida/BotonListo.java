/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MVC_IniciarPartida;

import java.awt.*;
import javax.swing.JButton;

/**
 * Boton verde donde el jugador confirma que ya escogio su tarjeta
 * @author josma
 */
public class BotonListo extends JButton {
    ///Renglon que muestra el estado de la tarjeta del jugador
    private String renglon1 = "Listo";
    //Contador de jugadores listos
    private String renglon2 = "";

    BotonListo() {
        setPreferredSize(new Dimension(190, 44));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    void mostrar(String renglon1, String renglon2) {
        this.renglon1 = renglon1;
        this.renglon2 = renglon2;
        getAccessibleContext().setAccessibleName(renglon1 + " " + renglon2);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilo.suavizar(g);
        Color fondo = isEnabled() ? Estilo.VERDE_AZULADO : Estilo.VERDE_AZULADO_TENUE;
        if (isEnabled() && getModel().isPressed()) {
            //Cuando se mantiene presionado se oscurece 
            fondo = fondo.darker();
        }
        g2.setColor(fondo);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g2.setColor(Color.WHITE);
        g2.setFont(Estilo.SUBTITULO);
        FontMetrics fm = g2.getFontMetrics();
        //Centrar
        if (renglon2 == null || renglon2.isEmpty()) {
            g2.drawString(renglon1, (getWidth() - fm.stringWidth(renglon1)) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
        } else {
            g2.drawString(renglon1, (getWidth() - fm.stringWidth(renglon1)) / 2, getHeight() / 2 - 2);
            g2.setFont(Estilo.PEQUENA);
            fm = g2.getFontMetrics();
            g2.drawString(renglon2, (getWidth() - fm.stringWidth(renglon2)) / 2, getHeight() / 2 + fm.getAscent());
        }
        g2.dispose();
    }
}
