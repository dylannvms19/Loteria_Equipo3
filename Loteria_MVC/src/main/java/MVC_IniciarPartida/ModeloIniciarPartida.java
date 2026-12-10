/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package MVC_IniciarPartida;

import Comunicacion.ComunicacionIniciarPartida;
import DTOS.JugadorDTO;
import DTOS.PartidaDTO;
import DTOS.TarjetaDTO;
import Dominio.IDominio;
import Griton.IGriton;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author josma
 */
public class ModeloIniciarPartida implements IModeloIniciarPartida{

    private final IDominio dominio;
    private final ComunicacionIniciarPartida comunicacion;
    private final List<IVistaIniciarPartida> observadores = new ArrayList<>();
    private JugadorDTO jugador;
    private List<TarjetaDTO> tarjetas = new ArrayList<>();
    private TarjetaDTO tarjetaSeleccionada;
    private boolean seleccionHabilitada;
    private String aviso = "Esperando el inicio de la selección de tarjetas...";
    private boolean listoParaIniciar;
    private final boolean anfitrion;
    // Solo el par anfitrión tiene gritón; en los demás pares es null.
    private final IGriton griton;
    private boolean partidaIniciada;

    public ModeloIniciarPartida(IDominio dominio, ComunicacionIniciarPartida comunicacion,
            int idJugador, boolean anfitrion, IGriton griton) {
        if (dominio == null || comunicacion == null) {
            throw new IllegalArgumentException("El modelo necesita dominio y comunicación.");
        }
        if (anfitrion && griton == null) {
            throw new IllegalArgumentException("El par anfitrión necesita al gritón.");
        }
        this.dominio = dominio;
        this.comunicacion = comunicacion;
        this.anfitrion = anfitrion;
        this.griton = griton;
        this.jugador = buscarJugador(dominio.getEstado(), idJugador);
        comunicacion.conectarModelo(this);
    }

    // ---------------- Observer ----------------

    public void attach(IVistaIniciarPartida observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void detach(IVistaIniciarPartida observador) {
        observadores.remove(observador);
    }

    private void notificar() {
        for (IVistaIniciarPartida observador : List.copyOf(observadores)) {
            observador.update(this);
        }
    }

    // ---------------- Casos de entrada ----------------

    /**
     * Found message del caso de uso anterior (llega sin parámetros a través de
     * Mensajería): carga las tarjetas y habilita la selección.
     */
    public void actualizar() {
        cargarTarjetas();
        if (tarjetaSeleccionada == null && !listoParaIniciar) {
            seleccionHabilitada = true;
            aviso = "Escoge tu tarjeta con las flechas y pulsa Listo.";
        }
        notificar();
        // Cada par termina el caso de uso anterior en un momento distinto: publica lo que sabe
        // para que quien ya apartó tarjeta se la vuelva a mandar (ver actualizar(partida)).
        comunicacion.publicar(dominio.getEstado());
    }

    /** Otro par apartó una tarjeta: se incorpora su foto y se refresca la vista. */
    public void actualizar(PartidaDTO partida) {
        if (partida == null) {
            return;
        }
        try {
            dominio.incorporarEstadoRemoto(partida);
        } catch (IllegalArgumentException e) {
            if (!listoParaIniciar) {
                aviso = "Se ignoró un mensaje inválido: " + e.getMessage();
                notificar();
            }
            // Si ya todos tienen tarjeta, la foto venía atrasada y no hace falta avisar.
            return;
        }
        PartidaDTO local = dominio.getEstado();
        jugador = buscarJugador(local, jugador.getId());
        if (tarjetaSeleccionada != null && jugador.getCartasTabla().isEmpty()) {
            // Dos pares apartaron la misma tarjeta a la vez y la conservó el de id menor.
            aviso = "Otro jugador apartó la tarjeta " + tarjetaSeleccionada.getId()
                    + " al mismo tiempo. Escoge otra.";
            tarjetaSeleccionada = null;
            seleccionHabilitada = true;
        } else if (tarjetaSeleccionada == null && !seleccionHabilitada) {
            // Si ya llegó la foto de otro par, la selección empezó aunque a este par
            // no le haya llegado el aviso de inicio.
            seleccionHabilitada = true;
            aviso = "Escoge tu tarjeta con las flechas y pulsa Listo.";
        }
        if (tarjetasApartadas(partida) < tarjetasApartadas(local)) {
            // El otro par sabe menos que este (abrió su CU4 después): se le reenvía lo que se sabe.
            comunicacion.publicar(local);
        }
        cargarTarjetas();
        revisarInicio();
        notificar();
        if (listoParaIniciar && anfitrion) {
            iniciarPartida();
        }
    }

    // ---------------- Acciones ----------------

    public void cargarTarjetas() {
        tarjetas = dominio.getTarjetasDisponibles();
    }

    public void apartarTarjeta(int idTarjeta) {
        if (!seleccionHabilitada) {
            return;
        }
        boolean adjudicada = dominio.apartarTarjeta(jugador.getId(), idTarjeta);
        if (adjudicada) {
            PartidaDTO partida = dominio.getEstado();
            comunicacion.publicar(partida);
            jugador = buscarJugador(partida, jugador.getId());
            tarjetaSeleccionada = buscarTarjeta(idTarjeta);
            seleccionHabilitada = false;
            aviso = "Apartaste la tarjeta " + idTarjeta + ". Esperando a los demás jugadores...";
        } else {
            aviso = "La tarjeta " + idTarjeta + " ya está ocupada. Escoge otra.";
        }
        cargarTarjetas();
        if (tarjetaSeleccionada != null) {
            tarjetaSeleccionada = buscarTarjeta(tarjetaSeleccionada.getId());
        }
        revisarInicio();
        notificar();
        if (listoParaIniciar && anfitrion) {
            iniciarPartida();
        }
    }

    /** Solo en el anfitrión: baraja el mazo y pone a cantar al gritón. */
    public void iniciarPartida() {
        if (!anfitrion || partidaIniciada || !listoParaIniciar) {
            return;
        }
        partidaIniciada = true;
        dominio.barajar();
        griton.iniciar();
        aviso = "¡Todos tienen tarjeta! Se barajó el mazo y el gritón comenzó a cantar.";
        notificar();
    }

    private void revisarInicio() {
        listoParaIniciar = dominio.todosTienenTarjeta();
        if (listoParaIniciar) {
            seleccionHabilitada = false;
            if (!partidaIniciada) {
                aviso = anfitrion ? "Todos tienen tarjeta. Barajando..."
                        : "Todos tienen tarjeta. ¡Que empiece la partida!";
            }
        }
    }

    // ---------------- Consultas (IModeloIniciarPartida) ----------------

    @Override
    public List<TarjetaDTO> getTarjetas() {
        return List.copyOf(tarjetas);
    }

    @Override
    public TarjetaDTO getTarjetaSeleccionada() {
        return tarjetaSeleccionada;
    }

    @Override
    public boolean isSeleccionHabilitada() {
        return seleccionHabilitada;
    }

    @Override
    public List<JugadorDTO> getJugadores() {
        return dominio.getEstado().getJugadores().stream()
                .filter(j -> j.getId() != jugador.getId())
                .toList();
    }

    @Override
    public String getAviso() {
        return aviso;
    }

    public boolean isListoParaIniciar() {
        return listoParaIniciar;
    }

    public boolean isAnfitrion() {
        return anfitrion;
    }

    // ---------------- Auxiliares ----------------

    /** Cuántos jugadores ya tienen tarjeta según una foto (los que no, viajan sin tabla). */
    private static int tarjetasApartadas(PartidaDTO partida) {
        return (int) partida.getJugadores().stream()
                .filter(j -> j.getCartasTabla() != null && !j.getCartasTabla().isEmpty()).count();
    }

    private TarjetaDTO buscarTarjeta(int idTarjeta) {
        for (TarjetaDTO tarjeta : tarjetas) {
            if (tarjeta.getId() == idTarjeta) {
                return tarjeta;
            }
        }
        return null;
    }

    private static JugadorDTO buscarJugador(PartidaDTO partida, int idJugador) {
        return partida.getJugadores().stream().filter(j -> j.getId() == idJugador).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Jugador local desconocido: " + idJugador));
    }
    
}
