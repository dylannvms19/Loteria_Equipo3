/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MVC_IniciarPartida;

import java.awt.*;

/**
 *Esta es una clase auxiliar que sirve para poder usar variables, colores o estilos
 * sin la necesidad de estarlos declarando o creando una y otra vez cada 
 * que los ocupe
 * @author josma
 */
final class Estilo {
    static final Color FONDO = new Color(245, 230, 197);
    static final Color ROJO = new Color(160, 46, 46);
    static final Color DORADO = new Color(222, 166, 49);
    static final Color DORADO_OSCURO = new Color(150, 104, 20);
    static final Color VERDE_AZULADO = new Color(29, 104, 110);
    static final Color VERDE_AZULADO_TENUE = new Color(130, 168, 166);
    static final Color TEXTO = new Color(45, 35, 25);
    static final Color TEXTO_SUAVE = new Color(110, 95, 75);
    static final Color LISTO = new Color(46, 125, 70);
    static final Color PENDIENTE = new Color(170, 160, 145);
    static final Color[] BANDERINES = {
        new Color(233, 120, 30), new Color(214, 44, 118), new Color(76, 141, 64),
        new Color(230, 180, 40), new Color(46, 120, 170), new Color(200, 50, 45)
    };

    static final Font TITULO = new Font("SansSerif", Font.BOLD, 22);
    static final Font SUBTITULO = new Font("SansSerif", Font.BOLD, 13);
    static final Font NORMAL = new Font("SansSerif", Font.PLAIN, 13);
    static final Font PEQUENA = new Font("SansSerif", Font.PLAIN, 11);

    private Estilo() {
    }
    //Crea una copia del Graphics con antialiasing activado, para que los círculos
    //las esquinas redondeadas y el texto se vean suaves y no tan pixeleados
    static Graphics2D suavizar(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }
}
