package DTOS;

import DTOS.JugadorDTO.Premio;
import java.io.Serializable;
import java.util.EnumSet;
import java.util.Set;

public record ConfiguracionPartida(Nivel dificultad, Nivel velocidad, Set<Premio> premios) implements Serializable {
    public enum Nivel {
        FACIL("Fácil", 5, 6000), INTERMEDIO("Intermedio", 3, 5000), DIFICIL("Difícil", 1, 3000);

        private final String etiqueta;
        private final int cartas;
        private final int intervalo;

        Nivel(String etiqueta, int cartas, int intervalo) {
            this.etiqueta = etiqueta;
            this.cartas = cartas;
            this.intervalo = intervalo;
        }

        @Override public String toString() { return etiqueta; }
    }

    public static final ConfiguracionPartida PREDETERMINADA = new ConfiguracionPartida(Nivel.FACIL, Nivel.DIFICIL);

    public ConfiguracionPartida(Nivel dificultad, Nivel velocidad) {
        this(dificultad, velocidad, EnumSet.allOf(Premio.class));
    }

    public ConfiguracionPartida {
        if (dificultad == null || velocidad == null) {
            throw new IllegalArgumentException("Elige la dificultad y la velocidad de canto.");
        }
        // Las configuraciones serializadas antes de incluir los premios permitían todos.
        var seleccion = premios == null ? EnumSet.allOf(Premio.class) : EnumSet.of(Premio.BUENAS);
        if (premios != null) seleccion.addAll(premios);
        premios = Set.copyOf(seleccion);
    }

    public boolean permite(Premio premio) { return premio != null && premios.contains(premio); }
    public int cartasVisibles() { return dificultad.cartas; }
    public int intervaloMs() { return velocidad.intervalo; }
}
