package pruebas;

import Comunicacion.ComunicacionPartida;
import Dominio.FachadaDominio;
import Dominio.Jugador;
import Griton.Griton;
import MVC_JugarPartida.ControlPartida;
import MVC_JugarPartida.IModelo;
import MVC_JugarPartida.ModeloPartida;
import java.util.List;
import java.util.Random;
import javax.swing.SwingUtilities;

/** Comprueba el refresco de dos observadores sin abrir ventanas. */
public final class PruebaJuego {

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(PruebaJuego::probar);
        System.out.println("Prueba MVC de Jugar correcta.");
    }

    private static void probar() {
        Jugador ana = new Jugador(1, "Ana", 0);
        Jugador beto = new Jugador(2, "Beto", 0);
        FachadaDominio dominio = new FachadaDominio(List.of(ana, beto), new Random(7));
        ComunicacionPartida enlace = new ComunicacionPartida();
        ModeloPartida modelo = new ModeloPartida(dominio, enlace);
        enlace.conectarGriton(new Griton(dominio, modelo::cartaGritada));
        ControlPartida control = new ControlPartida(modelo);
        IModelo[] recibido = new IModelo[2];
        modelo.attach(estado -> recibido[0] = estado);
        modelo.attach(estado -> recibido[1] = estado);
        try {
            control.marcarCasilla(ana, 0);
            verificar(recibido[0] == modelo && recibido[1] == modelo, "Las vistas reciben el IModelo");
            verificar(!recibido[0].getCasillasMarcadas(ana)[0], "No permite marcar antes de gritar");
            control.jalarCarta();
            verificar(recibido[1].getCartaActual() != null, "La segunda vista puede consultar la carta");
            int posicion = modelo.getCartasTabla(ana).indexOf(modelo.getCartaActual());
            while (posicion < 0 && !modelo.isFinalizada()) {
                control.jalarCarta();
                posicion = modelo.getCartasTabla(ana).indexOf(modelo.getCartaActual());
            }
            verificar(posicion >= 0 && !modelo.isFinalizada(), "Sale una carta del tablero");
            control.marcarCasilla(ana, posicion);
            verificar(recibido[1].getJugadores(beto).getFirst().getCasillasMarcadas()[posicion],
                    "La miniatura refleja la marca del otro jugador");
        } finally {
            enlace.cerrar();
        }
    }

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }
}
