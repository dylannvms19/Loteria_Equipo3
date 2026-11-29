/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package Griton;

/**
 * Permite controlar la extracción manual o automática de cartas en el anfitrión.
 * @author josma
 */
public interface IGriton {
    //Iniciar griton
    public void iniciar();
    
    //Detener griton
    public void detener();
    
    //Siguiente carta
    public void siguiente();
    
    //Cambiar el intervalo de velocidad
    public void cambiarIntervalo(int ms);
    
    //Gritón automatico si o no 
    public  boolean isAutomatico();
    
    //obtener el intervalo actual
    public int getIntervalo();
    
}
