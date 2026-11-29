package MVC_JugarPartida;

import Comunicacion.ComunicacionPartida;
import DTOS.PartidaDTO;
import Dominio.*;
import Dominio.Partida.MetodoVictoria;
import java.util.ArrayList;
import java.util.List;

public class ModeloPartida implements IModelo {

    //Fachada del dominio
    private final IDominio dominio;
    //Enlace con la red (Mensajería) y temp del modo automatico
    private final ComunicacionPartida comunicacionPartida;
    //Array de las vistas suscritas (metiches), una por jugador local y una red
    private final List<IVista> observadores = new ArrayList<IVista>();

    //Inicializamos las variables
    public ModeloPartida(IDominio dominio, ComunicacionPartida comunicacionPartida) {
        if (dominio == null || comunicacionPartida == null) {
            throw new IllegalArgumentException("El modelo no funciona sin dominio y comunicación");
        }
        this.dominio = dominio;
        this.comunicacionPartida = comunicacionPartida;
        comunicacionPartida.conectarModelo(this);
    }

    //Consulta directa al dominio, nomas IModelo la lee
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

    //Regresa a todos menos al consultante, por asi decirlo 
    @Override
    public List<ResumenJugador> getJugadores(Jugador jugador) {
        //Creamos un arreglo para los jugadores
        List<ResumenJugador> otros = new ArrayList<ResumenJugador>();
        //Hacemos un for para ir agregando a los jugadores que no coincidan con el id
        //del jugador de este par
        for (ResumenJugador item : dominio.getJugadores()) {
            if (jugador == null || item.getIdJugador() != jugador.getIdJugador()) {
                otros.add(item);
            }
        }
        return otros;
    }

    @Override
    public int getPuntaje(Jugador jugador) {
        return dominio.getPuntaje(jugador);
    }

    @Override
    public String getAviso() {
        return dominio.getAviso();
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
        return comunicacionPartida.isAutomatico();
    }

    @Override
    public int getIntervalo() {
        return comunicacionPartida.getIntervalo();
    }

    //OBSERVADORES DE SUSCRIPCIÓN Y NOTIFICACIÓN
    @Override
    public void attach(IVista observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    @Override
    public void detach(IVista observador) {
        observadores.remove(observador);
    }

    public void actualizar(PartidaDTO partidaRecibida) {
        if (partidaRecibida == null) {
            return;
        }
        dominio.incorporarEstadoRemoto(partidaRecibida);
        notificar();
    }

    /**
     * Este metodo notifica a todas las vistas que el estado cambio Pero antes
     * de eso comunicación detiene la partida SI la partida finalizo o ya no
     * quedan cartas
     */
    public void notificar() {

        //Attach = suscribirse / enchufar
        //Detach = desuscribirse / desenchufar
        comunicacionPartida.detenerSiFinalizo();
        // Se recorre una copia de la lista donde si alguna vista hace detach
        // durante su update(), la lista original cambia pero este for no se rompe
        // evitando que el programa truene
        for (IVista observador : new ArrayList<IVista>(observadores)) {
            observador.update(this);
        }

    }

    //Estos metodos vienen desde el control partida o desde el gritón
    public void jalarCarta() {
        //Si la partida ya se acabo, regresa
        if (dominio.isFinalizada()) {
            return;
        }
        Carta carta = dominio.jalarCarta(); //Jalamos la carta
        //notificar al resto de suscriptores 
        notificar();
        if (carta != null) {
            PartidaDTO dto = dominio.getEstado();
            comunicacionPartida.publicar(dto);
        }
    }
    
        /**
     * Marca una casilla de la tabla del jugador.
     * Si el dominio la acepta, se publica la foto a los demás pares.
     */
    public void marcarCasilla(Jugador jugador, int posicion) {
        boolean aceptada = dominio.marcarCasilla(jugador, posicion);
        notificar();
        if (aceptada) {
            
            PartidaDTO dto = dominio.getEstado();
            comunicacionPartida.publicar(dto);
        }
    }

    /**
     * Reclama Chorro, Cuatro esquinas, Centro o Buenas.
     * Si el dominio lo acepta, se publica el nuevo estado (puntaje, fin...).
     */
    public void reclamarPremio(Jugador jugador, MetodoVictoria metodo) {
        boolean aceptada = dominio.reclamarPremio(jugador, metodo);
        notificar();
        if (aceptada) {
            PartidaDTO dto = dominio.getEstado();
            comunicacionPartida.publicar(dto);
        }
    }

    /**
     * El jugador sale de la partida. El dominio no regresa boolean aquí,
     * así que se publica siempre que la partida siguiera en curso.
     */
    public void abandonarPartida(Jugador jugador) {
        if (dominio.isFinalizada()) {
            return;
        }
        dominio.abandonarPartida(jugador);
        notificar();
        PartidaDTO dto = dominio.getEstado();
        comunicacionPartida.publicar(dto);
    }

    /** Inicia o pausa el modo automático del Gritón (vía comunicación). */
    public void cambiarAutomatico() {
        comunicacionPartida.cambiarAutomatico();
    }

    /** Cambia cada cuántos milisegundos grita el Gritón en automático. */
    public void cambiarIntervalo(int milisegundos) {
        comunicacionPartida.cambiarIntervalo(milisegundos);
    }

    /**
     * Una vista se cerró: se quita de los observadores. Si ya no queda
     * ninguna, se detiene el Gritón para que no siga gritando cartas.
     */
    public void cerrarVista(IVista vista) {
        detach(vista);
        if (observadores.isEmpty()) {
            comunicacionPartida.detener();
        }
    }
}
