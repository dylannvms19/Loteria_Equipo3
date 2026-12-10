package Ensamblador;

import DTOS.ConfiguracionPartida;
import DTOS.EstadoUnion;
import DTOS.JugadorDTO.Avatar;
import Directorio.DireccionPar;
import Dominio.IDominio;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Prueba integral TCP P2P de CU2: aprobación, rechazo, difusión a pares, cupo lleno (4/4) e inicio automático de partida. */
public class PruebaUnirseTCP {

    private static void esperar(java.util.function.BooleanSupplier cond, String msg) throws Exception {
        long fin = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < fin) {
            if (cond.getAsBoolean()) return;
            Thread.sleep(40);
        }
        throw new AssertionError("Timeout esperando: " + msg);
    }

    public static void main(String[] args) throws Exception {
        DireccionPar d1 = new DireccionPar(1, "127.0.0.1", 6201);
        DireccionPar d2 = new DireccionPar(2, "127.0.0.1", 6202);
        DireccionPar d3 = new DireccionPar(3, "127.0.0.1", 6203);
        DireccionPar d4 = new DireccionPar(4, "127.0.0.1", 6204);
        DireccionPar d5 = new DireccionPar(5, "127.0.0.1", 6205);

        AtomicInteger iniciosAutomaticos = new AtomicInteger(0);

        try (EnsambladorUnirse p1 = new EnsambladorUnirse(d1, d1, "Anfitrion", "A", true);
             EnsambladorUnirse p2 = new EnsambladorUnirse(d2, d1, "Invitado2", "B", false);
             EnsambladorUnirse p3 = new EnsambladorUnirse(d3, d1, "Invitado3", "C", false);
             EnsambladorUnirse p4 = new EnsambladorUnirse(d4, d1, "Invitado4", "D", false);
             EnsambladorUnirse p5 = new EnsambladorUnirse(d5, d1, "Invitado5", "A", false)) {

            for (EnsambladorUnirse p : List.of(p1, p2, p3, p4)) {
                p.getModelo().setAlCompletarCupo(() -> {
                    List<IDominio.Participante> lista = p.getModelo().getJugadores().stream()
                            .map(j -> new IDominio.Participante(j.getId(), j.getNombre(), Avatar.desdeCodigo(j.getAvatar())))
                            .toList();
                    p.getDominio().prepararDemo(lista, 1, ConfiguracionPartida.PREDETERMINADA);
                    iniciosAutomaticos.incrementAndGet();
                });
            }

            p1.iniciarRed();
            p2.iniciarRed();
            p3.iniciarRed();
            p4.iniciarRed();
            p5.iniciarRed();

            // 1. Invitado 2 solicita -> Anfitrión aprueba
            p2.getControl().solicitarUnirse();
            esperar(() -> p1.getModelo().getSolicitudesPendientes().size() == 1, "solicitud de p2 en p1");
            p1.getControl().aprobar(2);
            esperar(() -> p2.getModelo().getEstado() == EstadoUnion.APROBADA
                    && p2.getModelo().getJugadores().size() == 2, "p2 aprobado con 2 jugadores");

            // 2. Invitado 3 solicita -> Anfitrión rechaza -> re-solicita -> Anfitrión aprueba
            p3.getControl().solicitarUnirse();
            esperar(() -> p1.getModelo().getSolicitudesPendientes().size() == 1, "solicitud de p3 en p1");
            p1.getControl().rechazar(3);
            esperar(() -> p3.getModelo().getEstado() == EstadoUnion.RECHAZADA, "p3 rechazado");

            p3.getControl().solicitarUnirse();
            esperar(() -> p1.getModelo().getSolicitudesPendientes().size() == 1, "re-solicitud de p3 en p1");
            p1.getControl().aprobar(3);
            esperar(() -> p3.getModelo().getEstado() == EstadoUnion.APROBADA
                    && p2.getModelo().getJugadores().size() == 3, "p3 aprobado y p2 notificado (3 jugadores)");

            // 3. Invitado 4 completa el cupo (4/4) -> se dispara inicio automático en los 4 pares
            p4.getControl().solicitarUnirse();
            esperar(() -> p1.getModelo().getSolicitudesPendientes().size() == 1, "solicitud de p4 en p1");
            p1.getControl().aprobar(4);
            esperar(() -> iniciosAutomaticos.get() == 4, "inicio automatico de partida en los 4 pares");

            // Verifica que los 4 pares tienen tablas listas (16 casillas) y todos los demás pares en Directorio
            for (EnsambladorUnirse p : List.of(p1, p2, p3, p4)) {
                if (p.getDominio().getEstado().getJugadores().get(0).getCartasTabla().size() != 16) {
                    throw new AssertionError("No se asignaron tablas al iniciar partida.");
                }
                if (p.getDirectorio().listarOtros(p.getDominio().getEstado().getJugadores().get(0).getId()).size() < 3) {
                    // Verificar por cantidad total en directorio (4 pares)
                    if (p.getDirectorio().tamano() < 4) {
                        throw new AssertionError("Faltan direcciones de pares en Directorio: " + p.getDirectorio().tamano());
                    }
                }
            }

            // 4. Un 5to invitado que solicite ya con sala 4/4 recibe PARTIDA_LLENA automáticamente
            p5.getControl().solicitarUnirse();
            esperar(() -> p5.getModelo().getEstado() == EstadoUnion.PARTIDA_LLENA
                    || p5.getModelo().getEstado() == EstadoUnion.PARTIDA_INICIADA, "p5 rechazado al estar llena/iniciada");

            System.out.println("OK CU2 + INICIO AUTOMATICO 4/4: Aprobacion, rechazo, difusion P2P, inicio automatico en los 4 pares y rechazo de 5to jugador verificados!");
        }
    }
}
