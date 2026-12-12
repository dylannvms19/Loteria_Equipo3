package MVC_JugarPartida;

import Comunicacion.ComunicacionPartida;
import DTOS.PartidaDTO;
import DTOS.ConfiguracionPartida;
import Griton.ReceptorCarta;
import DTOS.CartaDTO;
import Dominio.CartaNoGritadaException;
import Dominio.IDominio;
import DTOS.JugadorDTO.Premio;
import DTOS.JugadorDTO;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Coordina el dominio, las vistas y el enlace de red en el hilo de Swing. */
public class ModeloPartida implements IModelo, ReceptorCarta {

    private final IDominio dominio;
    private final ComunicacionPartida comunicacion;
    private final List<IVista> observadores = new ArrayList<>();
    private final int idLocal;
    private PartidaDTO estado;
    private String avisoLocal;
    private JugadorDTO local;
    private boolean automatico;
    private int intervalo;
    private boolean iniciada = true;

    @Override public ConfiguracionPartida getConfiguracion() { return estado.getConfiguracion(); }

    public ModeloPartida(IDominio dominio, ComunicacionPartida comunicacion, int idLocal) {
        if (dominio == null || comunicacion == null) {
            throw new IllegalArgumentException("El modelo necesita dominio y comunicación.");
        }
        this.dominio = dominio;
        this.comunicacion = comunicacion;
        this.idLocal = idLocal;
        leerEstado();
        intervalo = estado.getConfiguracion().intervaloMs();
        comunicacion.conectarModelo(this);
    }

    public String getNombreLocal() { return local.getNombre(); }
    public String getAvatarLocal() { return local.getAvatar(); }

    public void prepararEnRed() {
        iniciada = false;
    }

    public void iniciarGriton() {
        if (comunicacion.tieneGriton() && !iniciada && !isFinalizada()) {
            iniciada = true;
            comunicacion.iniciarGriton();
            comunicacion.siguiente();
        }
    }

    public void recibirPreparacion(PartidaDTO foto) {
        dominio.incorporarPerfilesDemo(foto);
        leerEstado();
    }

    public void publicarEstado() {
        comunicacion.publicar(estado);
    }

    /** Refresca las vistas después de incorporar una foto remota a la réplica. */
    public void actualizar(PartidaDTO foto) {
        if (foto == null) {
            return;
        }
        dominio.incorporarEstadoRemoto(foto);
        leerEstado();
        iniciada = true;
        // La vista consulta la réplica ya actualizada. Una foto recibida no se publica de nuevo.
        notificar();
    }

    public void notificar() {
        comunicacion.detenerSiFinalizo();
        automatico = comunicacion.isAutomatico();
        intervalo = comunicacion.tieneGriton() ? comunicacion.getIntervalo() : estado.getConfiguracion().intervaloMs();
        for (IVista vista : List.copyOf(observadores)) {
            vista.update(this);
        }
    }

    @Override
    public void cartaGritada() {
        terminarAccion(true);
    }

    public void jalarCarta() {
        if (iniciada && !isFinalizada() && comunicacion.tieneGriton()) {
            comunicacion.siguiente();
        }
    }

    public void marcarCasilla(int posicion) {
        if (puedeJugar()) {
            try {
                terminarAccion(dominio.marcarCasilla(idLocal, posicion));
            } catch (CartaNoGritadaException e) {
                avisoLocal = e.getMessage();
                notificar();
            }
        }
    }

    public void reclamarPremio(Premio metodo) {
        if (puedeJugar()) {
            terminarAccion(dominio.reclamarPremio(idLocal, metodo));
        }
    }

    public void abandonarPartida() {
        if (puedeJugar()) {
            terminarAccion(dominio.abandonarPartida(idLocal));
        }
    }

    private boolean puedeJugar() {
        return iniciada && !isFinalizada() && local.isActivo();
    }

    private void leerEstado() {
        estado = dominio.getEstado();
        avisoLocal = null;
        local = estado.getJugadores().stream().filter(j -> j.getId() == idLocal)
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Jugador local desconocido."));
    }


    private void terminarAccion(boolean aceptada) {
        leerEstado();
        if (aceptada) {
            publicarEstado();
        }
        notificar();
    }

    public void cambiarAutomatico() {
        if (iniciada && !isFinalizada() && comunicacion.tieneGriton()) {
            comunicacion.cambiarAutomatico();
        }
    }

    public void cambiarIntervalo(int milisegundos) {
        if (comunicacion.tieneGriton()) {
            comunicacion.cambiarIntervalo(milisegundos);
        }
    }

    public void cerrarVista(IVista vista) {
        detach(vista);
        if (observadores.isEmpty()) {
            comunicacion.detener();
        }
    }

    public void attach(IVista vista) {
        if (vista != null && !observadores.contains(vista)) {
            observadores.add(vista);
        }
    }

    public void detach(IVista vista) {
        observadores.remove(vista);
    }

    @Override
    public List<CartaDTO> getCartasTabla() {
        return copiarCartas(local.getCartasTabla());
    }

    @Override
    public boolean[] getCasillasMarcadas() {
        return local.getCasillasMarcadas().clone();
    }

    @Override
    public CartaDTO getCartaActual() {
        return copiarCarta(estado.getCartaActual());
    }

    @Override
    public List<CartaDTO> getCartasGritadas() {
        var cartas = estado.getCartasGritadas();
        int inicio = Math.max(0, cartas.size() - estado.getConfiguracion().cartasVisibles());
        return copiarCartas(cartas.subList(inicio, cartas.size()));
    }

    @Override
    public List<JugadorDTO> getJugadores() {
        return estado.getJugadores().stream()
                .filter(j -> j.getId() != idLocal)
                .map(j -> {
                    var copia = new JugadorDTO(j.getId(), j.getNombre(), copiarCartas(j.getCartasTabla()),
                            j.getCasillasMarcadas().clone(), j.getPuntaje(), j.isConfirmarInicio(), j.isActivo(), j.getPremios());
                    copia.setAvatar(j.getAvatar());
                    return copia;
                })
                .toList();
    }

    @Override
    public List<Posicion> getPosiciones() {
        var jugadores = estado.getJugadores().stream()
                .sorted(Comparator.comparingInt(JugadorDTO::getPuntaje).reversed()
                        .thenComparingInt(JugadorDTO::getId))
                .toList();
        List<Posicion> posiciones = new ArrayList<>();
        int puesto = 1;
        for (int i = 0; i < jugadores.size(); i++) {
            JugadorDTO jugador = jugadores.get(i);
            if (i > 0 && jugador.getPuntaje() != jugadores.get(i - 1).getPuntaje()) {
                puesto = i + 1;
            }
            posiciones.add(new Posicion(puesto, jugador.getNombre(), jugador.getPuntaje()));
        }
        return List.copyOf(posiciones);
    }

    @Override
    public int getPuntaje() {
        return local.getPuntaje();
    }

    @Override
    public String getAviso() {
        if (avisoLocal != null) {
            return avisoLocal;
        }
        return iniciada ? estado.getAviso() : "Esperando a que los jugadores estén listos...";
    }

    @Override
    public boolean isIniciada() {
        return iniciada;
    }

    @Override
    public boolean isFinalizada() {
        return estado.isFinalizada();
    }

    @Override
    public boolean hayCartas() {
        return estado.isHayCartas();
    }

    @Override
    public boolean isAutomatico() {
        return automatico;
    }

    @Override
    public int getIntervalo() {
        return intervalo;
    }

    @Override
    public boolean isJugadorActivo() {
        return local.isActivo();
    }

    private static List<CartaDTO> copiarCartas(List<CartaDTO> cartas) {
        return cartas.stream().map(ModeloPartida::copiarCarta).toList();
    }

    private static CartaDTO copiarCarta(CartaDTO carta) {
        return carta == null ? null : new CartaDTO(carta.getId(), carta.getNombre(), carta.getImagen());
    }
}
