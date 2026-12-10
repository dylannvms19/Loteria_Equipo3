package Ensamblador;

import Comunicacion.DispatcherFactory;
import Comunicacion.Receptor;
import Comunicacion.ServidorTCP;
import DTOS.ConfiguracionPartida;
import Directorio.*;
import MVCRegistrarJugador.VistaRegistro;
import MVC_IniciarPartida.VistaIniciarPartida;
import MVC_SolicitarUnirse.*;
import Mensajeria.SerializadorMensajes;
import java.awt.*;
import java.util.Arrays;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import javax.swing.*;

/** Registro real, aprobación de ingresos y votación en la misma ventana, por TCP local. */
public final class PruebaIngresoInicio {
    private static JButton boton(Container padre, String texto) {
        for (Component componente : padre.getComponents()) {
            if (componente instanceof JButton b && b.isShowing() && b.isEnabled()
                    && texto.equals(b.getText())) return b;
            if (componente instanceof Container hijo) {
                JButton b = boton(hijo, texto);
                if (b != null) return b;
            }
        }
        return null;
    }

    private static <T> T esperar(Callable<T> consulta, String paso) throws Exception {
        long limite = System.nanoTime() + 8_000_000_000L;
        do {
            var tarea = new FutureTask<>(consulta);
            SwingUtilities.invokeAndWait(tarea);
            T valor = tarea.get();
            if (valor != null) return valor;
            Thread.sleep(30);
        } while (System.nanoTime() < limite);
        throw new AssertionError(paso);
    }

    private static void pulsar(JFrame ventana, String texto) throws Exception {
        JButton b = esperar(() -> boton(ventana, texto), texto);
        SwingUtilities.invokeAndWait(b::doClick);
    }

    private static <T extends JFrame> T ultima(Class<T> clase) throws Exception {
        return esperar(() -> Arrays.stream(Frame.getFrames()).filter(clase::isInstance)
                .filter(Frame::isShowing).map(clase::cast).reduce((a,b) -> b).orElse(null), clase.getName());
    }

    public static void main(String[] args) throws Exception {
        try {
            ejecutar(args.length == 0 ? 3 : Integer.parseInt(args[0]));
        } catch (Exception | AssertionError fallo) {
            fallo.printStackTrace();
            System.exit(1);
        }
        System.exit(0);
    }

    private static void ejecutar(int cantidad) throws Exception {
        if (cantidad < 2 || cantidad > 4) throw new IllegalArgumentException("Indica 2, 3 o 4.");
        var receptor = new Receptor();
        var salida = DispatcherFactory.crear();
        receptor.attach(new ServicioDirectorio(new DirectorioPares(), salida, new SerializadorMensajes()));
        var central = new ServidorTCP(0, receptor, DirectorioCentral.IDENTIFICADOR);
        central.iniciar();
        var redes = new java.util.ArrayList<EnsambladorRed>();
        JFrame[] salas = new JFrame[cantidad];
        try {
            for (int i = 0; i < cantidad; i++) {
                var red = EnsambladorRed.paraRegistro(new DireccionPar(0, "127.0.0.1", central.getPuertoEscucha()));
                redes.add(red);
                SwingUtilities.invokeAndWait(() -> EnsambladorRegistro.abrir(red));
                VistaRegistro registro = ultima(VistaRegistro.class);
                String avatar = String.valueOf((char) ('A' + i));
                SwingUtilities.invokeAndWait(() -> registro.registrar("Jugador " + avatar, avatar));
                if (i == 0) {
                    esperar(() -> boton(registro, "Configurar sala"), "reserva del anfitrión");
                    SwingUtilities.invokeAndWait(() -> registro.configurar(ConfiguracionPartida.PREDETERMINADA));
                }
                pulsar(registro, "Ir a sala de espera");
                if (i == 0) {
                    salas[i] = ultima(VistaAprobacion.class);
                } else {
                    salas[i] = ultima(VistaUnirse.class);
                    pulsar(salas[i], "Solicitar unirse");
                    pulsar(salas[0], "Aceptar");
                    if (i == 1) {
                        pulsar(salas[1], "Solicitar inicio");
                        pulsar(salas[0], "Rechazar inicio");
                        esperar(() -> boton(salas[1], "Solicitar inicio"), "restaurar tras rechazo");
                    }
                }
            }
            if (cantidad < 4) {
                pulsar(salas[0], "Solicitar inicio");
                for (int i = 1; i < cantidad; i++) pulsar(salas[i], "Aceptar inicio");
            }
            esperar(() -> Arrays.stream(Frame.getFrames()).filter(VistaIniciarPartida.class::isInstance)
                    .filter(Frame::isShowing).count() == cantidad ? true : null, "CU4 en todos los pares");
            System.out.println("OK registro, ingreso, rechazo y selección con " + cantidad + " jugadores");
        } finally {
            SwingUtilities.invokeAndWait(() -> { for (Frame f : Frame.getFrames()) f.dispose(); });
            redes.forEach(EnsambladorRed::close);
            central.cerrar();
            salida.cerrar();
        }
    }
}
