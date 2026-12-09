/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MVC_IniciarPartida;

import DTOS.CartaDTO;
import java.awt.*;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;

/**
 * Dibuja una carta de lotería, si tuvieramos la imagen indicada por la carta
 * la usa, si no, dibuja una carta con su número y su nombre
 * @author josma
 */
public class CartaVista {
    //Si tuvieramos imagenes 
    // Guarda las imágenes ya cargadas para no leer el archivo cada vez que se repinta
    
    //No borrar por si me animo a agregar el repo de las imagenes
   private static final Map<String, Image> CACHE = new HashMap<>();

    private CartaVista() {
    }

    static void dibujar(Graphics2D g2, CartaDTO carta, int x, int y, int ancho, int alto) {
        // Marco blanco común a todas las cartas.
        g2.setColor(new Color(252, 248, 238));
        g2.fillRoundRect(x, y, ancho, alto, 6, 6);
        g2.setColor(new Color(120, 100, 70));
        g2.drawRoundRect(x, y, ancho - 1, alto - 1, 6, 6);
        if (carta == null) {
            return;
        }
        //Si tuviera imagen se dibuja 
        Image imagen = imagen(carta.getImagen());
        int m = 3;
        if (imagen != null) {
            g2.drawImage(imagen, x + m, y + m, ancho - 2 * m, alto - 2 * m, null);
            return;
        }
        
        //Si no hay imagen, un color propio para cada carta y 
        // repartir los tonos para que cartas con id consecutivo tengan colores muy distintos
        // Siempre da el mismo color para el mismo id, así la carta se reconoce en todas las pantallas
        float tono = (carta.getId() * 0.618034f) % 1f;
        g2.setColor(Color.getHSBColor(tono, 0.55f, 0.85f));
        g2.fillRect(x + m, y + m, ancho - 2 * m, alto - 2 * m);

        g2.setColor(new Color(255, 255, 255, 215));
        g2.fillRect(x + m, y + alto - m - 15, ancho - 2 * m, 15);
        //Numero de la carta
        g2.setColor(Estilo.TEXTO);
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString(String.valueOf(carta.getId()), x + m + 3, y + m + 12);
        //Nombre centrado en la banda que se dibuja más ariba
        g2.setFont(new Font("SansSerif", Font.PLAIN, 8));
        FontMetrics fm = g2.getFontMetrics();
        String nombre = recortar(carta.getNombre(), fm, ancho - 2 * m - 2);
        g2.drawString(nombre, x + (ancho - fm.stringWidth(nombre)) / 2, y + alto - m - 4);
    }

    private static String recortar(String texto, FontMetrics fm, int ancho) {
        if (texto == null) {
            return "";
        }
        String t = texto;
        while (t.length() > 1 && fm.stringWidth(t) > ancho) {
            t = t.substring(0, t.length() - 1);
        }
        return t;
    }
    
    //Busca la imagen y la devuelve, si no, se pinta de un color
    private static Image imagen(String ruta) {
        if (ruta == null) {
            return null;
        }
        if (!CACHE.containsKey(ruta)) {
            URL url = CartaVista.class.getResource(ruta);
            CACHE.put(ruta, url == null ? null : new ImageIcon(url).getImage());
        }
        return CACHE.get(ruta);
    } 
}
