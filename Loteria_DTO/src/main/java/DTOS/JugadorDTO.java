/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTOS;

/**
 *
 * @author MrGam
 */
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Transporta el tablero ordenado, las marcas, el puntaje y los premios de un jugador. */
public class JugadorDTO implements Serializable {

    public enum Avatar {
        A, B, C, D;

        public static Avatar desdeCodigo(String codigo) {
            for (Avatar avatar : values()) {
                if (avatar.name().equals(codigo)) return avatar;
            }
            throw new IllegalArgumentException("Elige uno de los cuatro avatares.");
        }
    }

    public enum Premio {
        CHORRO("Chorro"), CUATRO_ESQUINAS("Cuatro esquinas"), CENTRO("Centro"), BUENAS("Buenas");

        private final String nombre;

        Premio(String nombre) { this.nombre = nombre; }

        public String nombre() { return nombre; }
    }

    private int id;
    private String nombre;
    private List<CartaDTO> cartasTabla;
    private boolean[] casillasMarcadas;
    private String avatar;
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    private int puntaje;
    private boolean confirmarInicio;
    private boolean activo = true;
    private Set<Premio> premios = Set.of();

    public JugadorDTO() {
        this.cartasTabla = new ArrayList<>();
        this.casillasMarcadas = new boolean[16];
    }

    public JugadorDTO(int id, String nombre, List<CartaDTO> cartasTabla, boolean[] casillasMarcadas, int puntaje, boolean confirmarInicio) {
        this.id = id;
        this.nombre = nombre;
        this.cartasTabla = cartasTabla;
        this.casillasMarcadas = casillasMarcadas;
        this.puntaje = puntaje;
        this.confirmarInicio = confirmarInicio;
    }

    public JugadorDTO(int id, String nombre, List<CartaDTO> cartasTabla, boolean[] casillasMarcadas,
            int puntaje, boolean confirmarInicio, boolean activo, Set<Premio> premios) {
        this(id, nombre, cartasTabla, casillasMarcadas, puntaje, confirmarInicio);
        this.activo = activo;
        setPremios(premios);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<CartaDTO> getCartasTabla() {
        return cartasTabla;
    }

    public void setCartasTabla(List<CartaDTO> cartasTabla) {
        this.cartasTabla = cartasTabla;
    }

    public boolean[] getCasillasMarcadas() {
        return casillasMarcadas;
    }

    public void setCasillasMarcadas(boolean[] casillasMarcadas) {
        this.casillasMarcadas = casillasMarcadas;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public void setPuntaje(int puntaje) {
        this.puntaje = puntaje;
    }

    public boolean isConfirmarInicio() {
        return confirmarInicio;
    }

    public void setConfirmarInicio(boolean confirmarInicio) {
        this.confirmarInicio = confirmarInicio;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Set<Premio> getPremios() {
        return premios;
    }

    public void setPremios(Set<Premio> premios) {
        this.premios = Set.copyOf(premios);
    }
}
