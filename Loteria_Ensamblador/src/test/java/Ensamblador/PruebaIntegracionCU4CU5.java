package Ensamblador;   // mismo paquete para usar los métodos de integración

import DTOS.ConfiguracionPartida;
import DTOS.JugadorDTO;
import DTOS.PartidaDTO;
import Directorio.DireccionPar;
import Dominio.IDominio;
import MVC_IniciarPartida.VistaIniciarPartida;
import java.awt.Frame;
import java.util.*;
import javax.swing.SwingUtilities;

/** CU3 (simulado) → CU4 → CU5 con 4 pares por TCP; el par 4 termina el CU3 tarde. */
public class PruebaIntegracionCU4CU5 {
    static final int N = 4, BASE = 6500;
    static EnsambladorRed[] red = new EnsambladorRed[N + 1];
    static IDominio[] dom = new IDominio[N + 1];
    static VistaIniciarPartida[] cu4 = new VistaIniciarPartida[N + 1];
    static int fallas;
    static void check(boolean c, String m) { System.out.println((c ? "OK    " : "FALLA ") + m); if (!c) fallas++; }
    static void edt(Runnable r) throws Exception { SwingUtilities.invokeAndWait(r); }

    static void terminarCU3(int id, List<IDominio.Participante> ps) {
        // Lo mismo que hace EnsambladorUnirse cuando el CU3 confirma el inicio
        dom[id].prepararJugadores(ps, 1, ConfiguracionPartida.PREDETERMINADA);
        cu4[id] = EnsambladorIniciarPartida.abrirEnPartida(red[id], dom[id], 1);
        red[id].getMensajeria().enviar();
    }
    static long ventanas(String texto) {
        return Arrays.stream(Frame.getFrames()).filter(f -> f.isDisplayable() && f.getTitle().contains(texto)).count();
    }
    static boolean tieneTarjeta(int peer, int jugador) {
        return dom[peer].getEstado().getJugadores().stream().filter(j -> j.getId() == jugador)
                .anyMatch(j -> j.getCartasTabla() != null && !j.getCartasTabla().isEmpty());
    }

    public static void main(String[] a) throws Exception {
        List<IDominio.Participante> ps = new ArrayList<>();
        String[] nombres = {"", "Ana", "Beto", "Caro", "Dani"};
        for (int i = 1; i <= N; i++) ps.add(new IDominio.Participante(i, nombres[i], JugadorDTO.Avatar.values()[i - 1]));
        for (int id = 1; id <= N; id++) {
            red[id] = new EnsambladorRed(new DireccionPar(id, "127.0.0.1", BASE + id));
            for (int o = 1; o <= N; o++) if (o != id) red[id].getDirectorio().agregar(new DireccionPar(o, "127.0.0.1", BASE + o));
            red[id].iniciar();
            // CU1: registro (el anfitrión además crea la partida)
            dom[id] = IDominio.paraRegistro(id);
            dom[id].registrarJugador(nombres[id], JugadorDTO.Avatar.values()[id - 1].name());
            if (id == 1) dom[id].crearPartida(ConfiguracionPartida.PREDETERMINADA);
        }
        // CU3 termina en los pares 1, 2 y 3; el 4 todavía no
        edt(() -> { for (int id = 1; id <= 3; id++) terminarCU3(id, ps); });
        Thread.sleep(800);
        check(ventanas("Seleccionar tarjeta") == 3, "se abrió el CU4 en los 3 pares que terminaron el CU3");
        // El anfitrión aparta antes de que el par 4 abra su CU4
        edt(() -> cu4[1].seleccionarTarjeta(5));
        Thread.sleep(800);
        check(tieneTarjeta(2, 1) && tieneTarjeta(3, 1), "los pares 2 y 3 saben que el jugador 1 tiene tarjeta");
        // Ahora el par 4 termina su CU3 (tarde)
        edt(() -> terminarCU3(4, ps));
        Thread.sleep(1500);
        check(tieneTarjeta(4, 1), "el par 4, que llegó tarde, se enteró de la tarjeta del jugador 1");
        edt(() -> { cu4[2].seleccionarTarjeta(9); cu4[3].seleccionarTarjeta(12); });
        Thread.sleep(800);
        check(ventanas("Seleccionar tarjeta") == 4 && ventanas("Jugador") >= 0, "todavía nadie pasa a Jugar (falta el jugador 4)");
        edt(() -> cu4[4].seleccionarTarjeta(1));
        Thread.sleep(2000);
        check(ventanas("Seleccionar tarjeta") == 0, "se cerraron las 4 pantallas del CU4");
        long jugar = Arrays.stream(Frame.getFrames()).filter(f -> f.isDisplayable() && f.isVisible()).count();
        System.out.println("      ventanas abiertas: " + Arrays.stream(Frame.getFrames()).filter(f -> f.isDisplayable() && f.isVisible()).map(Frame::getTitle).toList());
        check(jugar == 4, "se abrió Jugar en los 4 pares");
        // El gritón lo inició el CU4 del anfitrión: deben empezar a salir cartas
        Thread.sleep(7500);
        PartidaDTO host = dom[1].getEstado();
        check(host.getCartaActual() != null, "el gritón está cantando (carta actual del anfitrión: "
                + (host.getCartaActual() == null ? "ninguna" : host.getCartaActual().getNombre()) + ")");
        int cantadas = host.getCartasGritadas().size();
        for (int id = 2; id <= N; id++) {
            int remotas = dom[id].getEstado().getCartasGritadas().size();
            check(remotas >= cantadas - 1 && remotas > 0, "el par " + id + " recibe las cartas en Jugar (" + remotas + " de " + cantadas + ")");
        }
        for (int id = 1; id <= N; id++) {
            final int p = id;
            check(dom[p].getEstado().getJugadores().stream().allMatch(j -> j.getCartasTabla().size() == 16),
                    "par " + p + ": los 4 jugadores juegan con la tabla que escogieron");
        }
        for (int jug = 1; jug <= N; jug++) {
            final int j1 = jug;
            List<Integer> ref = dom[1].getEstado().getJugadores().stream().filter(j -> j.getId() == j1).findFirst().get()
                    .getCartasTabla().stream().map(c -> c.getId()).toList();
            boolean igual = true;
            for (int p = 2; p <= N; p++) {
                List<Integer> otra = dom[p].getEstado().getJugadores().stream().filter(j -> j.getId() == j1).findFirst().get()
                        .getCartasTabla().stream().map(c -> c.getId()).toList();
                igual &= ref.equals(otra);
            }
            check(igual, "la tabla del jugador " + j1 + " es la misma en los 4 pares");
        }
        System.out.println(fallas == 0 ? "TODO BIEN" : "FALLAS: " + fallas);
        System.exit(fallas);
    }
}
