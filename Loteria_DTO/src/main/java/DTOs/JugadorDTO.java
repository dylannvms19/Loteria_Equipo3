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

public class JugadorDTO implements Serializable {

    private int id;
    private String nombre;
    private List<CartaDTO> cartasTabla;
    private boolean[] casillasMarcadas;
    private int puntaje;
    private boolean confirmarInicio;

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
}
