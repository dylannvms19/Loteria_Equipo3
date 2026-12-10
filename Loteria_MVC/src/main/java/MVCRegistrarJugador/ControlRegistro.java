package MVCRegistrarJugador;

import DTOS.ConfiguracionPartida;
import DTOS.EstadoRegistro;

public final class ControlRegistro {
    private final ModeloRegistro modelo;
    private final Runnable abrirDemo;

    public ControlRegistro(ModeloRegistro modelo, Runnable abrirDemo) {
        this.modelo = modelo;
        this.abrirDemo = abrirDemo;
    }

    public void registrar(String nombre, String avatar) { modelo.registrar(nombre, avatar); }
    public void configurar(ConfiguracionPartida ajustes) { modelo.configurar(ajustes); }

    public void continuarDemo() {
        if (modelo.getEstado() == EstadoRegistro.DISPONIBLE || modelo.getEstado() == EstadoRegistro.PUBLICADA) {
            abrirDemo.run();
        }
    }
}
