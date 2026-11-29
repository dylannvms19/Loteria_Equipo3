/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package Griton;

/**
 *
 * @author josma
 */
public interface IGriton {

    void iniciar();

    void detener();

    void siguiente();

    boolean isAutomatico();

    void cambiarIntervalo(int milisegundos);

    int getIntervalo();
    
}
