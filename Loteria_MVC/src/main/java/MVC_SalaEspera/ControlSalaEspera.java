package MVC_SalaEspera;

import DTOS.JugadorDTO;
import MVC_SolicitarUnirse.ControlUnirse;

public final class ControlSalaEspera {

    private final ModeloSalaEspera modelo;
    private ControlUnirse controlIngresos;

    public void conectarIngresos(ControlUnirse controlIngresos) {
        this.controlIngresos = controlIngresos;
        modelo.attach(this::revisarConfirmaciones);
    }

    private void revisarConfirmaciones(IModelo sala) {
        var jugadores = sala.getJugadores();
        if (jugadores.size() >= 2 && jugadores.size() < 4
                && jugadores.stream().allMatch(JugadorDTO::isConfirmarInicio)) {
            cerrar();
        }
    }

    public ControlSalaEspera(ModeloSalaEspera modelo) {
        this.modelo = modelo;
    }

    public void solicitarInicio() {
        modelo.solicitarInicio();
    }

    public void actualizarSala() {
        modelo.notificar();
    }

    public void responderInicio(boolean respuesta) {
        modelo.responderInicio(respuesta);
    }

    public void cerrar() {
        if (controlIngresos != null) {
            controlIngresos.pasarASeleccion(modelo.getJugadores());
        }
    }
}
