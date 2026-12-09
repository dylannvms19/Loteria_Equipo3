/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTOS;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
/**
 *Este DTO se encarga de enviar una tarjeta y su estado
 * si esta ocupada o no 
 * @author josma
 */
public class TarjetaDTO implements Serializable {
    private int id;
    private List<CartaDTO> cartas;
    private boolean ocupada;

    public TarjetaDTO() {
        this.cartas = new ArrayList<>();
    }

    public TarjetaDTO(int id, List<CartaDTO> cartas, boolean ocupada) {
        this.id = id;
        this.cartas = cartas;
        this.ocupada = ocupada;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public List<CartaDTO> getCartas() {
        return cartas;
    }

    public void setCartas(List<CartaDTO> cartas) {
        this.cartas = cartas;
    }

    public boolean isOcupada() {
        return ocupada;
    }

    public void setOcupada(boolean ocupada) {
        this.ocupada = ocupada;
    }
}
