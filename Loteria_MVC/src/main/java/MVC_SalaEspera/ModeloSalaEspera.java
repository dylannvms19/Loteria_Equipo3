package MVC_SalaEspera;

import Comunicacion.ComunicacionSalaEspera;
import DTOS.JugadorDTO;
import Dominio.IDominioSalaEspera;
import java.util.ArrayList;
import java.util.List;

/**
 * modelo para el caso de uso sala espera
 */
public final class ModeloSalaEspera implements IModelo {

    private final IDominioSalaEspera dominio;
    private final ComunicacionSalaEspera comunicacion;
    private final List<IVista> observadores = new ArrayList<>();

    public ModeloSalaEspera(IDominioSalaEspera dominio, ComunicacionSalaEspera comunicacion) {
        this.dominio = dominio;
        this.comunicacion = comunicacion;
    }

    public void solicitarInicio() {
        JugadorDTO jugador = dominio.solicitarInicio();
        if (jugador != null) {
            comunicacion.publicar(jugador);
            notificar();
        }
    }

    public void responderInicio(boolean confirmarInicio) {
        JugadorDTO jugador = dominio.responderInicio(confirmarInicio);
        if (jugador != null) {
            comunicacion.publicar(jugador);
            notificar();
        }
    }

    public void actualizar(JugadorDTO jugador) {
        dominio.actualizar(jugador);
        notificar();
    }

    public void attach(IVista observador) {
        observadores.add(observador);
    }

    public void detach(IVista observador) {
        observadores.remove(observador);
    }

    public void notificar() {
        for (IVista observador : new ArrayList<>(observadores)) {
            observador.update(this);
        }
    }

    @Override
    public List<JugadorDTO> getJugadores() {
        return dominio.getJugadores();
    }

    @Override
    public JugadorDTO getJugadorLocal() {
        return dominio.getJugadorLocal();
    }
}
