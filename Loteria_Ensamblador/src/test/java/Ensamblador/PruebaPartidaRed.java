package Ensamblador;

import Comunicacion.ComunicacionPartida;
import Directorio.DireccionPar;
import Dominio.FachadaDominio;
import Dominio.Jugador;
import Dominio.Partida.MetodoVictoria;
import MVC_JugarPartida.ControlPartida;
import MVC_JugarPartida.IModelo;
import MVC_JugarPartida.ModeloPartida;
import java.net.ServerSocket;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import javax.swing.SwingUtilities;

/** Dos pares por TCP con observadores de prueba en el hilo de Swing. */
public final class PruebaPartidaRed {

    private static final class Sesion implements AutoCloseable {
        final EnsambladorRed red;
        final ComunicacionPartida enlace;
        final Jugador jugador;
        final ModeloPartida modelo;
        final ControlPartida control;
        final AtomicInteger mensajes = new AtomicInteger();
        IModelo vista;

        Sesion(DireccionPar propia, DireccionPar otra) {
            List<Jugador> jugadores = List.of(new Jugador(1, "Ana", 0), new Jugador(2, "Beto", 0));
            jugador = jugadores.get(propia.idPar() - 1);
            red = new EnsambladorRed(propia);
            red.getDirectorio().agregar(otra);
            enlace = new ComunicacionPartida(red.getMensajeria());
            modelo = EnsambladorPartida.conectarModelo(new FachadaDominio(jugadores, new Random(7)),
                    enlace, propia.idPar());
            control = new ControlPartida(modelo);
        }

        void iniciar() throws Exception {
            red.getMensajeria().attach(consulta -> mensajes.incrementAndGet());
            red.iniciar();
            SwingUtilities.invokeAndWait(() -> {
                modelo.attach(actualizado -> {
                    verificar(SwingUtilities.isEventDispatchThread(), "La vista debe actualizarse en Swing");
                    vista = actualizado;
                });
                modelo.notificar();
                enlace.preparar(red.getIdLocal());
            });
        }

        @Override
        public void close() throws Exception {
            SwingUtilities.invokeAndWait(enlace::cerrar);
            red.close();
        }
    }

    public static void main(String[] args) throws Exception {
        DireccionPar a;
        DireccionPar b;
        try (ServerSocket puertoA = new ServerSocket(0); ServerSocket puertoB = new ServerSocket(0)) {
            a = new DireccionPar(1, "127.0.0.1", puertoA.getLocalPort());
            b = new DireccionPar(2, "127.0.0.1", puertoB.getLocalPort());
        }
        try (Sesion anfitrion = new Sesion(a, b); Sesion invitado = new Sesion(b, a)) {
            anfitrion.iniciar();
            SwingUtilities.invokeAndWait(() -> verificar(anfitrion.vista.getCartaActual() == null,
                    "El anfitrión espera al invitado"));
            invitado.iniciar();
            esperar(() -> invitado.vista.getCartaActual() != null, "El invitado recibe la primera carta");
            SwingUtilities.invokeAndWait(() -> {
                verificar(anfitrion.vista == anfitrion.modelo && invitado.vista == invitado.modelo,
                        "Las vistas reciben IModelo");
                verificar(anfitrion.vista.isAutomatico() && !invitado.vista.isAutomatico(),
                        "Solo el anfitrión activa su reloj");
                anfitrion.control.cambiarAutomatico();
                verificar(anfitrion.vista.getCartaActual().equals(invitado.vista.getCartaActual()),
                        "Ambos pares reciben la misma carta");
                int cartas = invitado.vista.getCartasGritadas().size();
                invitado.control.jalarCarta();
                verificar(invitado.vista.getCartasGritadas().size() == cartas, "El invitado no extrae cartas");
                invitado.control.marcarCasilla(invitado.jugador, -1);
                verificar(invitado.vista.getAviso().contains("Posición"), "Una marca inválida se rechaza");
                prepararFila(anfitrion, invitado.jugador);
            });
            esperar(() -> invitado.vista.getCartaActual().equals(anfitrion.vista.getCartaActual()),
                    "El invitado recibe las cartas para su fila");

            SwingUtilities.invokeAndWait(() -> invitado.control.marcarCasilla(invitado.jugador, 0));
            esperar(() -> anfitrion.vista.getJugadores(anfitrion.jugador).getFirst().getCasillasMarcadas()[0],
                    "La marca del invitado aparece en su miniatura remota");
            SwingUtilities.invokeAndWait(() -> {
                for (int i = 1; i < 4; i++) {
                    invitado.control.marcarCasilla(invitado.jugador, i);
                }
                invitado.control.reclamarPremio(invitado.jugador, MetodoVictoria.CHORRO);
            });
            esperar(() -> anfitrion.vista.getPuntaje(invitado.jugador) == 10, "El anfitrión recibe el premio");

            int mensajesAntes = anfitrion.mensajes.get();
            int respuestasAntes = invitado.mensajes.get();
            SwingUtilities.invokeAndWait(invitado.modelo::publicarEstado);
            esperar(() -> anfitrion.mensajes.get() == mensajesAntes + 1,
                    "El anfitrión recibe la foto con el mismo premio por segunda vez");
            Thread.sleep(300);
            SwingUtilities.invokeAndWait(() -> {
                verificar(anfitrion.vista.getPuntaje(invitado.jugador) == 10
                        && invitado.vista.getPuntaje(invitado.jugador) == 10, "No se duplica el puntaje");
                verificar(invitado.mensajes.get() == respuestasAntes, "El anfitrión no reenvía la foto");
            });

            SwingUtilities.invokeAndWait(() -> invitado.control.abandonarPartida(invitado.jugador));
            esperar(() -> anfitrion.vista.isFinalizada() && invitado.vista.isFinalizada(),
                    "El abandono cierra ambas réplicas");
        }
        try (Sesion anfitrion = new Sesion(a, b); Sesion invitado = new Sesion(b, a)) {
            invitado.iniciar();
            SwingUtilities.invokeAndWait(() -> verificar(!invitado.vista.isIniciada(),
                    "El invitado espera al anfitrión"));
            anfitrion.iniciar();
            esperar(() -> invitado.vista.getCartasGritadas().size() >= 2,
                    "La señal de espera permite arrancar en orden inverso y el reloj sigue cantando");
        }
        System.out.println("Prueba TCP de Jugar correcta.");
    }

    private static void prepararFila(Sesion anfitrion, Jugador jugador) {
        var fila = anfitrion.vista.getCartasTabla(jugador).subList(0, 4);
        while (!anfitrion.vista.getCartasGritadas().containsAll(fila) && !anfitrion.vista.isFinalizada()) {
            anfitrion.control.jalarCarta();
        }
        verificar(!anfitrion.vista.isFinalizada(), "La fila debe completar antes de agotar la baraja");
    }

    private static void esperar(BooleanSupplier condicion, String mensaje) throws Exception {
        long limite = System.nanoTime() + TimeUnit.SECONDS.toNanos(6);
        boolean[] cumplida = {false};
        do {
            SwingUtilities.invokeAndWait(() -> cumplida[0] = condicion.getAsBoolean());
            if (cumplida[0]) {
                return;
            }
            Thread.sleep(25);
        } while (System.nanoTime() < limite);
        throw new AssertionError(mensaje);
    }

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }
}
