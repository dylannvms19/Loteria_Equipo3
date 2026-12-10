package presentacion;

import DTOS.JugadorDTO.Avatar;
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JLabel;

public final class AvatarVista {
    private AvatarVista() { }

    public static Color color(Avatar avatar) {
        return switch (avatar) {
            case A -> new Color(255, 200, 80);
            case B -> new Color(178, 219, 211);
            case C -> new Color(238, 209, 167);
            case D -> new Color(242, 186, 206);
        };
    }

    public static JLabel etiqueta(String codigo) {
        var etiqueta = new JLabel();
        if (codigo != null) {
            etiqueta.setText("Avatar " + codigo);
            etiqueta.setOpaque(true);
            etiqueta.setBackground(color(Avatar.desdeCodigo(codigo)));
            etiqueta.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        }
        return etiqueta;
    }
}
