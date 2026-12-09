/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package MVC_IniciarPartida;

/**
 * Observador del modelo donde al recibir el aviso consulta el estado
 * mediante la interfaz segregada del modelo
 * @author josma
 */
public interface IVistaIniciarPartida {
    void update(IModeloIniciarPartida consulta);
}
