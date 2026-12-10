package Ensamblador;

import Comunicacion.ComunicacionPartida;
import DTOS.JugadorDTO.Premio;
import DTOS.PartidaDTO;
import Directorio.DireccionPar;
import Dominio.IDominio;
import MVC_JugarPartida.ControlPartida;
import MVC_JugarPartida.ModeloPartida;
import MVC_JugarPartida.VistaPartida;
import java.awt.Component;
import java.awt.Container;
import java.net.ServerSocket;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.function.BooleanSupplier;
import javax.swing.JComponent;
import javax.swing.JLabel;
import java.util.function.Predicate;
import javax.swing.SwingUtilities;

/** Dos réplicas en loopback. Con --gui también verifica la miniatura dibujada por Swing. */
public class PruebaJugarTCP {
    private static class Par implements AutoCloseable {
        final EnsambladorRed red;
        final ComunicacionPartida enlace;
        final ModeloPartida modelo;
        final ControlPartida control;
        final VistaPartida vista;
        int publicaciones;
        int actualizaciones;
        PartidaDTO ultima;

        Par(int id, int puerto, boolean gui) {
            red = new EnsambladorRed(new DireccionPar(id, "127.0.0.1", puerto));
            enlace = new ComunicacionPartida(red.getMensajeria()) {
                @Override
                public void publicar(PartidaDTO foto) {
                    publicaciones++;
                    ultima = foto;
                    super.publicar(foto);
                }
            };
            var dominio = IDominio.crear(List.of(new IDominio.Participante(1, "Ana"),
                    new IDominio.Participante(2, "Beto")), id == 1);
            modelo = EnsambladorPartida.conectarModelo(dominio, enlace, id);
            control = new ControlPartida(modelo);
            vista = gui ? new VistaPartida(control, id == 1 ? "Ana" : "Beto", id == 1, true) : null;
            if (gui) {
                modelo.attach(vista);
                vista.setVisible(true);
            }
            modelo.attach(m -> actualizaciones++);
            modelo.notificar();
            red.iniciar();
        }

        @Override
        public void close() throws Exception {
            swing(() -> {
                enlace.cerrar();
                if (vista != null) {
                    vista.dispose();
                }
                return null;
            });
            red.close();
        }
    }

    private static <T> T swing(Callable<T> accion) throws Exception {
        FutureTask<T> tarea = new FutureTask<>(accion);
        SwingUtilities.invokeAndWait(tarea);
        return tarea.get();
    }

    private static void verificar(boolean ok, String caso) {
        if (!ok) {
            throw new AssertionError(caso);
        }
    }

    private static void esperar(BooleanSupplier condicion) throws Exception {
        long limite = System.nanoTime() + 5_000_000_000L;
        while (!swing(condicion::getAsBoolean)) {
            verificar(System.nanoTime() < limite, "Tiempo agotado esperando el estado remoto");
            Thread.sleep(10);
        }
    }

    private static boolean muestra(Container panel, Predicate<JComponent> criterio) {
        for (Component componente : panel.getComponents()) {
            if (componente instanceof JComponent c && criterio.test(c)) {
                return true;
            }
            if (componente instanceof Container hijo && muestra(hijo, criterio)) {
                return true;
            }
        }
        return false;
    }

    private static int puerto() throws Exception {
        try (ServerSocket reserva = new ServerSocket(0)) {
            return reserva.getLocalPort();
        }
    }

    public static void main(String[] args) throws Exception {
        boolean gui = List.of(args).contains("--gui");
        int puertoA = puerto();
        try (Par a = swing(() -> new Par(1, puertoA, gui))) {
            int puertoB = puerto();
            try (Par b = swing(() -> new Par(2, puertoB, gui))) {
                swing(() -> {
                    a.red.getDirectorio().agregar(new DireccionPar(2, "127.0.0.1", puertoB));
                    b.red.getDirectorio().agregar(new DireccionPar(1, "127.0.0.1", puertoA));
                    a.enlace.preparar(1);
                    b.enlace.preparar(2);
                    return null;
                });
                esperar(() -> b.modelo.isIniciada());
                int avisosDeInicio = swing(() -> {
                    a.control.cambiarAutomatico();
                    b.control.jalarCarta();
                    verificar(a.modelo.getCartasGritadas().size() == 1 && b.modelo.getCartasGritadas().size() == 1
                            && a.modelo.getCartaActual().getId() == b.modelo.getCartaActual().getId(), "Primer canto");
                    int publicaciones = a.publicaciones;
                    a.control.marcarCasilla(-1);
                    verificar(a.modelo.getAviso().contains("no válida") && a.publicaciones == publicaciones,
                            "Rechazo local sin publicación");
                    int sinGritar = a.modelo.getCartasTabla().getFirst().getId() == a.modelo.getCartaActual().getId() ? 1 : 0;
                    int actualizaciones = a.actualizaciones;
                    a.control.marcarCasilla(sinGritar);
                    String motivo = "Ana: esa carta todavía no ha sido gritada.";
                    verificar(a.actualizaciones == actualizaciones + 1 && motivo.equals(a.modelo.getAviso())
                            && !a.modelo.getCasillasMarcadas()[sinGritar] && a.publicaciones == publicaciones,
                            "La carta sin gritar se rechaza localmente con cero publicaciones");
                    if (gui) {
                        verificar(muestra(a.vista, c -> c instanceof JLabel l
                                && ("<html>" + motivo + "</html>").equals(l.getText())), "Motivo visible en Swing");
                    }
                    return b.publicaciones;
                });

                // Al menos tres filas quedan completas antes de extraer la última carta del mazo.
                while (swing(() -> a.modelo.getPuntaje() == 0)) {
                    int cartas = swing(() -> a.ultima.getCartasGritadas().size());
                    int cantada = swing(() -> a.modelo.getCartaActual().getId());
                    esperar(() -> b.modelo.getCartaActual().getId() == cantada);
                    int marca = swing(() -> {
                        var tabla = a.modelo.getCartasTabla();
                        for (int i = 0; i < tabla.size(); i++) {
                            if (tabla.get(i).getId() == a.modelo.getCartaActual().getId()) {
                                int antes = a.publicaciones;
                                if (gui) {
                                    a.vista.marcarCasilla(i);
                                } else {
                                    a.control.marcarCasilla(i);
                                }
                                verificar(a.publicaciones == antes + 1, "Una publicación por marca");
                                return i;
                            }
                        }
                        return -1;
                    });
                    if (marca >= 0) {
                        esperar(() -> b.modelo.getJugadores().getFirst().getCasillasMarcadas()[marca]);
                        swing(() -> {
                            if (gui) {
                                String nombre = a.modelo.getCartasTabla().get(marca).getNombre();
                                verificar(muestra(b.vista, c -> (nombre + " (marcada)").equals(c.getToolTipText())), "Miniatura en la ventana B");
                            }
                            a.control.reclamarPremio(Premio.CHORRO);
                            return null;
                        });
                    }
                    swing(() -> {
                        if (a.modelo.getPuntaje() == 0) {
                            int antes = a.publicaciones;
                            a.control.jalarCarta();
                            verificar(a.publicaciones == antes + 1, "Un anuncio publicado por canto");
                            verificar(a.ultima.getCartasGritadas().size() == cartas + 1, "Una extracción por canto");
                        }
                        return null;
                    });
                }
                esperar(() -> b.modelo.getJugadores().getFirst().getPuntaje() == 10);
                int cambios = swing(() -> {
                    a.red.getMensajeria().enviar(a.ultima);
                    return b.actualizaciones;
                });
                esperar(() -> b.actualizaciones > cambios);
                swing(() -> {
                    verificar(b.publicaciones == avisosDeInicio && b.modelo.getJugadores().getFirst().getPuntaje() == 10,
                            "La foto repetida se aplica sin eco ni puntos nuevos");
                    b.control.abandonarPartida();
                    return null;
                });
                esperar(a.modelo::isFinalizada);
            }
        }
        try (ServerSocket libre = new ServerSocket(puertoA)) {
            verificar(libre.isBound(), "Puerto liberado");
        }
        System.out.println("CU5 entre dos pares TCP correcto. Ventanas Swing: " + gui);
    }
}
