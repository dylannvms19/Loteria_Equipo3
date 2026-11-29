/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package MVC_JugarPartida;

/**
 * Recibe cambios del modelo y consulta el estado actualizado mediante IModelo.
 * @author josma
 */
public interface IVista {

    /** Refresca la vista consultando el estado que ya aplicó el modelo. */
    public void update(IModelo consulta);
}
