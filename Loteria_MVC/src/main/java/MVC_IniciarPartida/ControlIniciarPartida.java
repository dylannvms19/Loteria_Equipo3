/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MVC_IniciarPartida;

/**
 * Control coordina lo que pasa en la vista y se lo manda al modelo 
 * @author josma
 */
public class ControlIniciarPartida {
    private final ModeloIniciarPartida modelo;

    public ControlIniciarPartida(ModeloIniciarPartida modelo) {
        this.modelo = modelo;
    }

    public void apartarTarjeta(int idTarjeta) {
        modelo.apartarTarjeta(idTarjeta);
    }

    public void cerrarVista(IVistaIniciarPartida vista) {
        modelo.detach(vista);
    }
}
