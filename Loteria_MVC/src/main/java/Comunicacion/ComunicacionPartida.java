/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Comunicacion;

/**
 *
 * @author ori
 */
import DTOS.PartidaDTO;
import MVC_JugarPartida.ModeloPartida;
import Mensajeria.IConsultaMensaje;
import Mensajeria.IMensajeria;
import Mensajeria.IReceptorMensaje;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Enlace entre el MVC de la partida y el módulo de Mensajería. - Implementa
 * IReceptorMensaje para escuchar cuando llegan actualizaciones de la red. - Usa
 * IMensajeria para publicar el estado local (PartidaDTO) hacia los demás
 * jugadores. - Controla el temporizador local para jalar cartas en modo
 * automático.
 */
public class ComunicacionPartida implements IReceptorMensaje {

    private ModeloPartida modelo;
    private Timer temporizador;
    private IMensajeria mensajeria;

    /**
     * Constructor principal con inyección de dependencias. Suscribe
     * automáticamente este enlace como observador de Mensajería.
     */
    public ComunicacionPartida(IMensajeria mensajeria) {
        this.mensajeria = mensajeria;
        if (this.mensajeria != null) {
            this.mensajeria.attach(this);
        }

        this.temporizador = new Timer(3000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (modelo != null) {
                    modelo.jalarCarta();
                }
            }
        });
    }

    /**
     * Constructor vacío de respaldo para ejecución local sin red o pruebas
     * unitarias.
     */
    public ComunicacionPartida() {
        this(null);
    }

    public void conectarModelo(ModeloPartida modelo) {
        this.modelo = modelo;
    }

    /**
     * Salida del MVC hacia la red: envía el DTO con el estado actual de la
     * partida a todos los demás pares conectados.
     */
    public void publicar(PartidaDTO partida) {
        if (mensajeria != null && partida != null) {
            mensajeria.enviar(partida);
        }
    }

    /**
     * Extrae el PartidaDTO de solo lectura y pasa la actualización al hilo de
     * Swing para evitar conflictos al refrescar la interfaz gráfica.
     */
    @Override
    public void update(IConsultaMensaje consulta) {
        if (consulta == null) {
            return;
        }

        PartidaDTO partidaRecibida = consulta.getPartida();
        if (partidaRecibida == null) {
            return;
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (modelo != null) {
                    modelo.actualizar(partidaRecibida);
                    detenerSiFinalizo();
                }
            }
        });

    }

    public void detenerSiFinalizo() {
        if (modelo != null && (modelo.isFinalizada() || !modelo.hayCartas())) {
            detener();
        }
    }

    public void detener() {
        temporizador.stop();
    }

    public void cambiarAutomatico() {
        if (temporizador.isRunning()) {
            detener();
        } else if (modelo != null && !modelo.isFinalizada() && modelo.hayCartas()) {
            temporizador.start();
        }
        if (modelo != null) {
            modelo.notificar();
        }
    }

    public void cambiarIntervalo(int milisegundos) {
        if (milisegundos < 1000) {
            throw new IllegalArgumentException("Intervalo mínimo: 1000 ms.");
        }
        temporizador.setDelay(milisegundos);
        temporizador.setInitialDelay(milisegundos);
        if (temporizador.isRunning()) {
            temporizador.restart();
        }
        if (modelo != null) {
            modelo.notificar();
        }
    }

    public boolean isAutomatico() {
        return temporizador.isRunning();
    }

    public int getIntervalo() {
        return temporizador.getDelay();
    }
}
