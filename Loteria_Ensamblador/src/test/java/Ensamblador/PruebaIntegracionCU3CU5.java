package Ensamblador;

import DTOS.ConfiguracionPartida;
import DTOS.JugadorDTO;
import Directorio.DireccionPar;
import Dominio.IDominio;
import MVC_IniciarPartida.VistaIniciarPartida;
import MVC_SalaEspera.VistaSalaEspera;
import java.awt.Frame;
import java.util.*;
import javax.swing.SwingUtilities;

/** CU3 real (sala de espera) → CU4 → CU5 con 4 pares por TCP. */
public class PruebaIntegracionCU3CU5 {
    static final int N = 4, BASE = 6600;
    static EnsambladorRed[] red = new EnsambladorRed[N + 1];
    static IDominio[] dom = new IDominio[N + 1];
    static VistaSalaEspera[] sala = new VistaSalaEspera[N + 1];
    static VistaIniciarPartida[] cu4 = new VistaIniciarPartida[N + 1];
    static int fallas;
    static void check(boolean c, String m) { System.out.println((c ? "OK    " : "FALLA ") + m); if (!c) fallas++; }
    static void edt(Runnable r) throws Exception { SwingUtilities.invokeAndWait(r); }
    static long ventanas(String t) { return Arrays.stream(Frame.getFrames()).filter(f -> f.isDisplayable() && f.isVisible() && f.getTitle().contains(t)).count(); }

    public static void main(String[] a) throws Exception {
        String[] nombres = {"", "Ana", "Beto", "Caro", "Dani"};
        List<IDominio.Participante> ps = new ArrayList<>();
        List<JugadorDTO> enSala = new ArrayList<>();
        for (int i = 1; i <= N; i++) {
            JugadorDTO.Avatar av = JugadorDTO.Avatar.values()[i - 1];
            ps.add(new IDominio.Participante(i, nombres[i], av));
            JugadorDTO j = new JugadorDTO(i, nombres[i], List.of(), new boolean[0], 0, false);
            j.setAvatar(av.name()); enSala.add(j);
        }
        for (int id = 1; id <= N; id++) {
            red[id] = new EnsambladorRed(new DireccionPar(id, "127.0.0.1", BASE + id));
            for (int o = 1; o <= N; o++) if (o != id) red[id].getDirectorio().agregar(new DireccionPar(o, "127.0.0.1", BASE + o));
            red[id].iniciar();
            dom[id] = IDominio.paraRegistro(id);
            dom[id].registrarJugador(nombres[id], JugadorDTO.Avatar.values()[id - 1].name());
            if (id == 1) dom[id].crearPartida(ConfiguracionPartida.PREDETERMINADA);
        }
        // Igual que EnsambladorUnirse al llenarse la sala: abre el CU3 con el paso al CU4
        edt(() -> {
            for (int id = 1; id <= N; id++) {
                final int p = id;
                sala[p] = new EnsambladorSalaEspera(red[p]).abrir(enSala, () -> {
                    dom[p].prepararJugadores(ps, 1, ConfiguracionPartida.PREDETERMINADA);
                    cu4[p] = EnsambladorIniciarPartida.abrirEnPartida(red[p], dom[p], 1);
                    red[p].getMensajeria().enviar();
                });
            }
        });
        Thread.sleep(600);
        check(ventanas("Sala de espera") == 4, "se abrió la sala de espera (CU3) en los 4 pares");
        edt(() -> sala[1].solicitarInicio());
        Thread.sleep(1000);
        edt(() -> { for (int id = 2; id <= N; id++) sala[id].responderInicio(true); });
        Thread.sleep(2000);
        check(ventanas("Sala de espera") == 0, "con 4 confirmaciones se cerró la sala en los 4 pares");
        check(ventanas("Seleccionar tarjeta") == 4, "se abrió el CU4 en los 4 pares (found message)");
        int[] t = {0, 3, 7, 11, 15};
        edt(() -> { for (int id = 1; id <= N; id++) if (cu4[id] != null) cu4[id].seleccionarTarjeta(t[id]); });
        Thread.sleep(2500);
        check(ventanas("Seleccionar tarjeta") == 0, "todos apartaron tarjeta y se cerró el CU4");
        System.out.println("      ventanas: " + Arrays.stream(Frame.getFrames()).filter(f -> f.isDisplayable() && f.isVisible()).map(Frame::getTitle).toList());
        check(Arrays.stream(Frame.getFrames()).filter(f -> f.isDisplayable() && f.isVisible()).count() == 4, "se abrió Jugar en los 4 pares");
        Thread.sleep(7000);
        int cantadas = dom[1].getEstado().getCartasGritadas().size();
        check(cantadas > 0, "el gritón iniciado por el CU4 está cantando (" + cantadas + " cartas)");
        for (int id = 2; id <= N; id++) check(dom[id].getEstado().getCartasGritadas().size() >= cantadas - 1, "el par " + id + " recibe las cartas en Jugar");
        for (int id = 1; id <= N; id++) {
            final int p = id;
            int tabla = dom[1].getEstado().getJugadores().stream().filter(j -> j.getId() == p).findFirst().get().getCartasTabla().size();
            check(tabla == 16, "el jugador " + p + " juega con su tarjeta escogida");
        }
        System.out.println(fallas == 0 ? "TODO BIEN" : "FALLAS: " + fallas);
        System.exit(fallas);
    }
}
