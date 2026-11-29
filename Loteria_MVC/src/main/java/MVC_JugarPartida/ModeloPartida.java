package MVC_JugarPartida;

import Comunicacion.ComunicacionPartida;
import DTOS.PartidaDTO;
import Dominio.Carta;
import Dominio.IDominio;
import Dominio.Jugador;
import Dominio.Partida.MetodoVictoria;
import Dominio.ResumenJugador;
import java.util.ArrayList;
import java.util.List;

/** Coordina el dominio, las vistas y el enlace de red en el hilo de Swing. */
public class ModeloPartida implements IModelo {

    private final IDominio dominio;
    private final ComunicacionPartida comunicacion;
    private final List<IVista> observadores = new ArrayList<>();
    private int idLocal;
    private boolean iniciada = true;

    public ModeloPartida(IDominio dominio, ComunicacionPartida comunicacion) {
        if (dominio == null || comunicacion == null) {
            throw new IllegalArgumentException("El modelo necesita dominio y comunicación.");
        }
        this.dominio = dominio;
        this.comunicacion = comunicacion;
        comunicacion.conectarModelo(this);
    }

    public void prepararEnRed(int idLocal) {
        this.idLocal = idLocal;
        iniciada = false;
    }

    public void iniciarGriton() {
        if (idLocal == 1 && !iniciada && !isFinalizada()) {
            iniciada = true;
            comunicacion.iniciarGriton();
            comunicacion.siguiente();
        }
    }

    public void publicarEstado() {
        comunicacion.publicar(dominio.getEstado());
    }

    /** Refresca las vistas después de incorporar una foto remota a la réplica. */
    public void actualizar(PartidaDTO foto) {
        if (foto == null) {
            return;
        }
        dominio.incorporarEstadoRemoto(foto);
        iniciada = true;
        // La vista consulta la réplica ya actualizada. Una foto recibida no se publica de nuevo.
        notificar();
    }

    public void notificar() {
        comunicacion.detenerSiFinalizo();
        for (IVista vista : List.copyOf(observadores)) {
            vista.update(this);
        }
    }

    public void cartaGritada() {
        terminarAccion(true);
    }

    public void jalarCarta() {
        if (iniciada && !isFinalizada() && puedeControlarGriton()) {
            comunicacion.siguiente();
        }
    }

    public void marcarCasilla(Jugador jugador, int posicion) {
        if (puedeJugar(jugador)) {
            terminarAccion(dominio.marcarCasilla(jugador, posicion));
        }
    }

    public void reclamarPremio(Jugador jugador, MetodoVictoria metodo) {
        if (puedeJugar(jugador)) {
            terminarAccion(dominio.reclamarPremio(jugador, metodo));
        }
    }

    public void abandonarPartida(Jugador jugador) {
        if (puedeJugar(jugador)) {
            boolean activo = dominio.getJugadores().stream()
                    .anyMatch(item -> item.getIdJugador() == jugador.getIdJugador() && item.isActivo());
            if (activo) {
                dominio.abandonarPartida(jugador);
                terminarAccion(true);
            }
        }
    }

    private boolean puedeJugar(Jugador jugador) {
        return iniciada && !isFinalizada() && jugador != null
                && (idLocal == 0 || jugador.getIdJugador() == idLocal);
    }

    private boolean puedeControlarGriton() {
        return idLocal == 0 || idLocal == 1;
    }

    private void terminarAccion(boolean aceptada) {
        if (aceptada && idLocal != 0) {
            publicarEstado();
        }
        notificar();
    }

    public void cambiarAutomatico() {
        if (iniciada && !isFinalizada() && puedeControlarGriton()) {
            comunicacion.cambiarAutomatico();
        }
    }

    public void cambiarIntervalo(int milisegundos) {
        if (puedeControlarGriton()) {
            comunicacion.cambiarIntervalo(milisegundos);
        }
    }

    public void cerrarVista(IVista vista) {
        detach(vista);
        if (observadores.isEmpty()) {
            comunicacion.detener();
        }
    }

    @Override
    public void attach(IVista vista) {
        if (vista != null && !observadores.contains(vista)) {
            observadores.add(vista);
        }
    }

    @Override
    public void detach(IVista vista) {
        observadores.remove(vista);
    }

    @Override
    public List<Carta> getCartasTabla(Jugador jugador) {
        return dominio.getCartasTabla(jugador);
    }

    @Override
    public boolean[] getCasillasMarcadas(Jugador jugador) {
        return dominio.getCasillasMarcadas(jugador);
    }

    @Override
    public Carta getCartaActual() {
        return dominio.getCartaActual();
    }

    @Override
    public List<Carta> getCartasGritadas() {
        return dominio.getCartasGritadas();
    }

    @Override
    public List<ResumenJugador> getJugadores(Jugador jugador) {
        return dominio.getJugadores().stream()
                .filter(item -> jugador == null || item.getIdJugador() != jugador.getIdJugador()).toList();
    }

    @Override
    public int getPuntaje(Jugador jugador) {
        return dominio.getPuntaje(jugador);
    }

    @Override
    public String getAviso() {
        return iniciada ? dominio.getAviso() : "Esperando a que los dos jugadores estén listos...";
    }

    @Override
    public boolean isIniciada() {
        return iniciada;
    }

    @Override
    public boolean isFinalizada() {
        return dominio.isFinalizada();
    }

    @Override
    public boolean hayCartas() {
        return dominio.hayCartas();
    }

    @Override
    public boolean isAutomatico() {
        return comunicacion.isAutomatico();
    }

    @Override
    public int getIntervalo() {
        return comunicacion.getIntervalo();
    }
}
