package MVC_JugarPartida;

import DTOS.JugadorDTO.Premio;

/**
 * La vista comunica acciones al control; el control solo conoce al modelo.
 */
public class ControlPartida {

    private final ModeloPartida modelo;

    public ControlPartida(ModeloPartida modelo) {
        this.modelo = modelo;
    }

    public void jalarCarta() {
        modelo.jalarCarta();
    }

    public void marcarCasilla(int posicion) {
        modelo.marcarCasilla(posicion);
    }

    public void reclamarPremio(Premio metodo) {
        modelo.reclamarPremio(metodo);
    }

    public void abandonarPartida() {
        modelo.abandonarPartida();
    }

    public void cambiarAutomatico() {
        modelo.cambiarAutomatico();
    }

    public void cambiarIntervalo(int milisegundos) {
        modelo.cambiarIntervalo(milisegundos);
    }

    public void cerrarVista(IVista vista) {
        modelo.cerrarVista(vista);
    }
}
