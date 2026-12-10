package Comunicacion;

import DTOS.AvisoIngreso;
import DTOS.EstadoUnion;
import DTOS.JugadorDTO;
import DTOS.PartidaDTO;
import DTOS.RespuestaUnirse;
import DTOS.SolicitudUnirse;
import MVC_SolicitarUnirse.ModeloUnirse;
import Mensajeria.IConsultaUnirse;
import Mensajeria.IReceptorUnirse;
import Mensajeria.ISalidaUnirse;
import Mensajeria.TipoMensajeUnirse;
import javax.swing.SwingUtilities;

/**
 * Adaptador entre ModeloUnirse y MensajeriaUnirse.
 * Implementa un único receptor (IReceptorUnirse) y aísla al MVC de la red y de los hilos TCP.
 */
public class ComunicacionUnirse implements IReceptorUnirse {

    private final ISalidaUnirse mensajeria;
    private ModeloUnirse modelo;
    private boolean cerrada;

    public ComunicacionUnirse(ISalidaUnirse mensajeria) {
        this.mensajeria = mensajeria;
    }

    public void conectarModelo(ModeloUnirse modelo) {
        this.modelo = modelo;
    }

    public void preparar() {
        if (mensajeria != null) {
            mensajeria.attach(this);
        }
    }

    public void enviarSolicitud(JugadorDTO solicitante) {
        if (mensajeria != null) {
            mensajeria.solicitarUnirse(solicitante);
        }
    }

    public void responderSolicitud(int idDestino, EstadoUnion estado, PartidaDTO partida, String aviso) {
        if (mensajeria != null) {
            mensajeria.responderSolicitud(idDestino, estado, partida, aviso);
        }
    }

    public void anunciarSalaActualizada(JugadorDTO nuevoJugador, PartidaDTO partida) {
        if (mensajeria != null) {
            mensajeria.anunciarIngreso(nuevoJugador, partida);
        }
    }

    @Override
    public void update(IConsultaUnirse consulta) {
        if (consulta == null || cerrada || modelo == null) {
            return;
        }
        TipoMensajeUnirse tipo = consulta.getTipo();
        SolicitudUnirse sol = consulta.getSolicitud();
        RespuestaUnirse resp = consulta.getRespuesta();
        AvisoIngreso aviso = consulta.getAvisoIngreso();

        Runnable tarea = () -> {
            if (cerrada || modelo == null || tipo == null) {
                return;
            }
            switch (tipo) {
                case SOLICITUD -> {
                    if (sol != null) {
                        modelo.procesarSolicitud(sol.getSolicitante());
                    }
                }
                case RESPUESTA -> {
                    if (resp != null) {
                        modelo.procesarRespuesta(resp);
                    }
                }
                case AVISO_INGRESO -> {
                    if (aviso != null) {
                        modelo.incorporarSala(aviso.getPartida());
                    }
                }
            }
        };

        if (SwingUtilities.isEventDispatchThread()) {
            tarea.run();
        } else {
            SwingUtilities.invokeLater(tarea);
        }
    }

    public void cerrar() {
        cerrada = true;
        if (mensajeria != null) {
            mensajeria.detach(this);
        }
    }
}
