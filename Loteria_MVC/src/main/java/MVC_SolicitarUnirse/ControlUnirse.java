package MVC_SolicitarUnirse;

/** Recibe eventos de las vistas de CU2 y delega exclusivamente a ModeloUnirse. */
public class ControlUnirse {

    private final ModeloUnirse modelo;

    public ControlUnirse(ModeloUnirse modelo) {
        if (modelo == null) {
            throw new IllegalArgumentException("El control requiere un ModeloUnirse.");
        }
        this.modelo = modelo;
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
