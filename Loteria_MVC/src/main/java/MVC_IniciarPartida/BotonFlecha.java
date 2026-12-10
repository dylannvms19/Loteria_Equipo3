/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MVC_IniciarPartida;

import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import javax.swing.JButton;

/**
 *Esta clase es uno de los componentes de al vista
 * son los botones con los que el jugador puede desplazar las tarjetas que puede 
 * elegir, se uso graphics 2d para hacerlos
 * @author josma
 */
public class BotonFlecha extends JButton {
    //Esto es el movimiento del botón 
    //Si es true es hacia la derecha, si es false, hacia la izquierda  
    private final boolean derecha;

    BotonFlecha(boolean derecha, String descripcion) {
        this.derecha = derecha;
        //Estos de aquí son seteos para poder modificar 
        //el boton y que se pueda dibujar el triangulo tal cual en el 
        //storyboard
        setPreferredSize(new Dimension(34, 48));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        //Cuando el jugador pase su cursor, se activara con la manita
        //asi daremos un mejor entendimiento de que es un boton 
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText(descripcion);
        getAccessibleContext().setAccessibleName(descripcion);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilo.suavizar(g);
        int w = getWidth();
        int h = getHeight();
        //Aquí se crea el poligono (triangulo) si es hacia la derecha
        //se dibuja con la punta del centro apuntando a esa dirección 
        //si no, hacia la izquierda
        Polygon p = new Polygon();
        if (derecha) {
            p.addPoint(8, 6);
            p.addPoint(w - 8, h / 2);
            p.addPoint(8, h - 6);
        } else {
            p.addPoint(w - 8, 6);
            p.addPoint(8, h / 2);
            p.addPoint(w - 8, h - 6);
        }
        // Color dependiendo  el estado donde gris si está deshabilitado que significa que ya se
        //aparto tarjeta rojo si el mouse está encima y café que es el predeterminado
        g2.setColor(isEnabled() ? (getModel().isRollover() ? Estilo.ROJO : Estilo.TEXTO) : Estilo.PENDIENTE);
        //Contorno de 2px
        g2.setStroke(new BasicStroke(2f));
        g2.drawPolygon(p);
        g2.dispose();
    }
}
