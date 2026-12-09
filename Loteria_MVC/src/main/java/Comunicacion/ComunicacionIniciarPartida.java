/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Comunicacion;

import DTOS.PartidaDTO;
import MVC_IniciarPartida.ModeloIniciarPartida;
import Mensajeria.IConsultaMensaje;
import Mensajeria.IMensajeria;
import Mensajeria.IReceptorMensaje;
import javax.swing.SwingUtilities;

/**
 *
 * @author josma
 */
public class ComunicacionIniciarPartida implements IReceptorMensaje {
    
    private ModeloIniciarPartida modelo;
    private final IMensajeria mensajeria;

    public ComunicacionIniciarPartida(IMensajeria mensajeria) {
        if (mensajeria == null) {
            throw new IllegalArgumentException("La comunicación necesita Mensajería.");
        }
        this.mensajeria = mensajeria;
    }

    // Conecta el modelo y se suscribe a Mensajería
    //Este metodo es una propuesta (que ya se usa en el el caso de uso jugar)
    //como es una dirección bidireccional entre el modelo y la partida
    //uno tiene que iniciarse primero, entonces este metodo resuelve esta 
    //problematica 
    //AGREGAR AL DIAGRAMA
    public void conectarModelo(ModeloIniciarPartida modelo) {
        this.modelo = modelo;
        mensajeria.attach(this);
    }

    @Override
    public void update(IConsultaMensaje consulta) {
        if (consulta == null || modelo == null) {
            return;
        }
        // Leemos el sobre durante el aviso; Mensajería puede recibir otro enseguida.
        PartidaDTO partida = consulta.getPartida();
        // El dominio y la vista solo se tocan desde el hilo de Swing.
        SwingUtilities.invokeLater(() -> {
            if (partida == null) {
                modelo.actualizar();
            } else {
                modelo.actualizar(partida);
            }
        });
    }

    public void publicar(PartidaDTO partida) {
        mensajeria.enviar(partida);
    }

}
