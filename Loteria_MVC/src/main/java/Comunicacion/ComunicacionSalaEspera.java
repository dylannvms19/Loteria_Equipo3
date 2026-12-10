package Comunicacion;

import DTOS.JugadorDTO;
import DTOS.PartidaDTO;
import MVC_SalaEspera.ModeloSalaEspera;
import Mensajeria.IConsultaMensaje;
import Mensajeria.IMensajeria;
import Mensajeria.IReceptorMensaje;
import javax.swing.SwingUtilities;

public final class ComunicacionSalaEspera implements IReceptorMensaje {

    private static final String AVISO_SALA_ESPERA = "SalaEspera";
    private final IMensajeria mensajeria;
    private ModeloSalaEspera modelo;

    public ComunicacionSalaEspera(IMensajeria mensajeria) {
        this.mensajeria = mensajeria;
    }

    public void conectarModelo(ModeloSalaEspera modelo) {
        this.modelo = modelo;
    }

    public void publicar(JugadorDTO jugador) {
        PartidaDTO partida = new PartidaDTO();
        partida.setAviso(AVISO_SALA_ESPERA);
        partida.getJugadores().add(jugador);
        mensajeria.enviar(partida);
    }

    @Override
    public void update(IConsultaMensaje consulta) {
        PartidaDTO partida = consulta.getPartida();
        if (partida == null || !AVISO_SALA_ESPERA.equals(partida.getAviso())
                || partida.getJugadores() == null || partida.getJugadores().size() != 1) {
            return;
        }
        JugadorDTO jugador = partida.getJugadores().get(0);
        if (jugador != null && jugador.getId() == consulta.getRemitente()) {
            SwingUtilities.invokeLater(() -> {
                if (modelo != null) {
                    modelo.actualizar(jugador);
                }
            });
        }
    }
}
