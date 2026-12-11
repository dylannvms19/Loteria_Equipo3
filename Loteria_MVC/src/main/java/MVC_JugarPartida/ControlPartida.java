package MVC_JugarPartida;

import DTOS.JugadorDTO.Premio;
import Comunicacion.ComunicacionPartida;

/**
 * Recibe las acciones de juego y coordina la apertura de la vista.
 */
public class ControlPartida {

    private final ModeloPartida modelo;

    public ControlPartida(ModeloPartida modelo) {
        this.modelo = modelo;
    }

    private VistaPartida vista;
    private ComunicacionPartida enlace;
    private int idLocal;
    private int idAnfitrion;

    public void conectarVista(VistaPartida vista, ComunicacionPartida enlace, int idLocal, int idAnfitrion) {
        this.vista = vista;
        this.enlace = enlace;
        this.idLocal = idLocal;
        this.idAnfitrion = idAnfitrion;
    }

    public void iniciar() {
        try {
            modelo.attach(vista);
            vista.setLocationByPlatform(true);
            modelo.notificar();
            enlace.preparar(idLocal, idAnfitrion);
            vista.setVisible(true);
        } catch (RuntimeException e) {
            enlace.cerrar();
            modelo.detach(vista);
            cerrar();
            throw e;
        }
    }

    public void cerrar() {
        vista.dispose();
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
