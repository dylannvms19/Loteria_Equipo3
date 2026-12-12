package MVC_SolicitarUnirse;

import DTOS.EstadoUnion;
import DTOS.JugadorDTO;
import MVC_IniciarPartida.ControlIniciarPartida;
import MVC_SalaEspera.ControlSalaEspera;
import MVC_SalaEspera.IModelo;
import java.util.List;

public class ControlUnirse {

    private final ModeloUnirse modelo;

    public ControlUnirse(ModeloUnirse modelo) {
        if (modelo == null) {
            throw new IllegalArgumentException("El control requiere un ModeloUnirse.");
        }
        this.modelo = modelo;
    }

    private VistaUnirseBase vista;
    private boolean anfitrion;
    private boolean avanzando;
    private ControlIniciarPartida controlSeleccion;

    public void conectarSeleccion(ControlIniciarPartida controlSeleccion) {
        this.controlSeleccion = controlSeleccion;
    }

    public boolean puedePasarASeleccion(List<JugadorDTO> jugadores) {
        return !avanzando && jugadores.size() >= 2
                && (anfitrion || modelo.getEstado() == EstadoUnion.APROBADA)
                && (jugadores.size() == 4 || jugadores.stream().allMatch(JugadorDTO::isConfirmarInicio));
    }

    private ControlSalaEspera controlSala;

    public void conectarSala(VistaUnirseBase vista, boolean anfitrion, ControlSalaEspera controlSala) {
        this.vista = vista;
        this.anfitrion = anfitrion;
        this.controlSala = controlSala;
        modelo.attach(this::actualizarAdmision);
    }

    private void actualizarAdmision(IModeloUnirse consulta) {
        if (!avanzando && (anfitrion || consulta.getEstado() == EstadoUnion.APROBADA)) {
            controlSala.actualizarSala();
        }
    }

    public void iniciar() {
        modelo.notificar();
        vista.setLocationRelativeTo(null);
        vista.setVisible(true);
    }

    public void cerrar() {
        vista.dispose();
    }

    public boolean estaAvanzando() {
        return avanzando;
    }

    public void revisarCupo(IModelo sala) {
        if (sala.getJugadores().size() == 4) {
            pasarASeleccion(sala.getJugadores());
        }
    }

    public void pasarASeleccion(List<JugadorDTO> jugadores) {
        if (controlSeleccion == null || avanzando) {
            return;
        }
        avanzando = true;
        cerrar();
        controlSeleccion.iniciar();
    }

    public void solicitarUnirse() {
        modelo.solicitarUnirse();
    }

    public void aprobar(int idJugador) {
        modelo.aprobar(idJugador);
    }

    public void rechazar(int idJugador) {
        modelo.rechazar(idJugador);
    }
}
