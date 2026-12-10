package MVC_SalaEspera;

public final class ControlSalaEspera {

    private final ModeloSalaEspera modelo;

    public ControlSalaEspera(ModeloSalaEspera modelo) {
        this.modelo = modelo;
    }

    public void solicitarInicio() {
        modelo.solicitarInicio();
    }

    public void responderInicio(boolean respuesta) {
        modelo.responderInicio(respuesta);
    }

    public void cerrar() {
        // TODO: Conectar el controlador de Escoger Tarjeta  para completar la salida del CU3
    }
}
