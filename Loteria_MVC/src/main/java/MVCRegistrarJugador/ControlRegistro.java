package MVCRegistrarJugador;

import DTOS.ConfiguracionPartida;
import DTOS.EstadoRegistro;
import MVC_SolicitarUnirse.ControlUnirse;

public final class ControlRegistro {

    private final ModeloRegistro modelo;
    private ControlUnirse controlUnirse;

    public ControlRegistro(ModeloRegistro modelo) {
        this.modelo = modelo;
    }

    public void conectarUnirse(ControlUnirse controlUnirse) {
        this.controlUnirse = controlUnirse;
    }

    public void registrar(String nombre, String avatar) {
        modelo.registrar(nombre, avatar);
    }

    public void configurar(ConfiguracionPartida ajustes) {
        modelo.configurar(ajustes);
    }

    private VistaRegistro vista;
    private boolean continuando;

    public void iniciar(VistaRegistro vista) {
        this.vista = vista;
        vista.update(modelo);
        vista.setVisible(true);
    }

    public void cerrar() {
        if (vista != null) {
            vista.dispose();
        }
    }

    public boolean estaContinuando() {
        return continuando;
    }

    public void continuarDemo() {
        if (!continuando && controlUnirse != null && (modelo.getEstado() == EstadoRegistro.DISPONIBLE || modelo.getEstado() == EstadoRegistro.PUBLICADA)) {
            continuando = true;
            cerrar();
            controlUnirse.iniciar();
        }
    }
}
