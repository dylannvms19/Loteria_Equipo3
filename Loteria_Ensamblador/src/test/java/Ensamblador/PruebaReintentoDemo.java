package Ensamblador;

import Comunicacion.ComunicacionPartida;
import Comunicacion.IDispatcher;
import DTOS.*;
import Directorio.*;
import Dominio.IDominio;
import MVCRegistrarJugador.ModeloRegistro;
import MVC_JugarPartida.VistaPartida;
import Mensajeria.*;
import java.awt.Window;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

final class PruebaReintentoDemo {
    static void ejecutar() throws Exception {
        var host = new DireccionPar(8, "localhost", 6001);
        var invitado = new DireccionPar(7, "localhost", 6002);
        var central = new DireccionPar(0, "localhost", 6000);
        var grupo = new SesionDemoDTO(List.of(new SesionDemoDTO.Asiento(host, "Ana", JugadorDTO.Avatar.B),
                new SesionDemoDTO.Asiento(invitado, "Invitado", JugadorDTO.Avatar.A)), "");
        var ajustes = ConfiguracionPartida.PREDETERMINADA;
        var serializador = new SerializadorMensajes();
        var dominio = IDominio.paraRegistro(invitado.idPar());
        class Transporte implements IDispatcher {
            Mensajeria mensajeria;
            final Set<IReceptorMensaje> enlaces = new HashSet<>();
            int consultas;
            int publicaciones;
            int ventanasAbiertas;
            String aviso;

            public void enviar(byte[] datos, String ip, int puerto) {
                enviarConAviso(datos, ip, puerto, System.err::println);
            }

            public void enviarConAviso(byte[] datos, String ip, int puerto, Consumer<String> alFallar) {
                if (puerto != central.puerto()) {
                    if (++publicaciones == 1) throw new IllegalStateException("Falló la primera foto");
                    return;
                }
                try {
                    var solicitud = serializador.deserializar(datos);
                    var p = (PeticionRegistroDTO) solicitud.getContenido();
                    IContenidoMensaje respuesta = grupo;
                    if (p.operacion() == PeticionRegistroDTO.Operacion.RESERVAR) {
                        respuesta = new RespuestaRegistroDTO(EstadoRegistro.DISPONIBLE, host, ajustes, "Disponible", invitado.idPar());
                    } else if (++consultas == 1) {
                        throw new IllegalStateException("Dispatcher cerrado");
                    } else if (consultas == 2) {
                        alFallar.accept("Conexión rechazada");
                        return;
                    }
                    mensajeria.recibir(serializador.serializar(new Mensaje(solicitud.getId(), 0, respuesta)));
                } catch (java.io.IOException e) {
                    throw new AssertionError(e);
                }
            }
            public void cerrar() { }
        }
        var transporte = new Transporte();
        var red = new EnsambladorRed(invitado) {
            @Override public Mensajeria getMensajeria() { return transporte.mensajeria; }
        };
        transporte.mensajeria = new Mensajeria(invitado, transporte, red.getDirectorio(), serializador) {
            @Override public synchronized void attach(IReceptorMensaje obs) {
                super.attach(obs);
                if (obs instanceof ComunicacionPartida) transporte.enlaces.add(obs);
            }
            @Override public synchronized void detach(IReceptorMensaje obs) {
                super.detach(obs);
                transporte.enlaces.remove(obs);
            }
        };
        red.getDirectorio().setServidor(central);
        var registro = new ModeloRegistro(dominio, transporte.mensajeria);
        var puente = new PuenteDemo(red, dominio, registro);
        Runnable continuar = () -> puente.consultar(() -> transporte.ventanasAbiertas++);
        try {
            SwingUtilities.invokeAndWait(() -> {
                registro.attach(m -> transporte.aviso = m.getAviso());
                transporte.mensajeria.attach(registro);
                registro.registrar("Invitado", "A");
            });
            for (String motivo : List.of("Dispatcher cerrado", "Conexión rechazada", "Falló la primera foto")) {
                SwingUtilities.invokeAndWait(continuar);
                SwingUtilities.invokeAndWait(() -> {
                    if (!transporte.aviso.contains(motivo) || registro.getEstado() != EstadoRegistro.DISPONIBLE
                            || transporte.ventanasAbiertas != 0 || !transporte.enlaces.isEmpty() || !ventanas().isEmpty()) {
                        throw new AssertionError("Fallo sin limpiar o sin motivo en la vista: " + transporte.aviso);
                    }
                });
            }
            // Dominio ya asignó las tablas y rechazaría una segunda preparación.
            var tabla = dominio.getEstado().getJugadores().getFirst().getCartasTabla().stream().map(CartaDTO::getId).toList();
            SwingUtilities.invokeAndWait(continuar);
            SwingUtilities.invokeAndWait(continuar);
            SwingUtilities.invokeAndWait(() -> {
                if (tabla.size() != 16 || !tabla.equals(dominio.getEstado().getJugadores().getFirst()
                        .getCartasTabla().stream().map(CartaDTO::getId).toList()) || transporte.ventanasAbiertas != 1
                        || transporte.enlaces.size() != 1 || ventanas().size() != 1 || transporte.consultas != 4) {
                    throw new AssertionError("El reintento debe conservar las tablas, una ventana y un enlace");
                }
            });
        } finally {
            SwingUtilities.invokeAndWait(() -> {
                ventanas().forEach(Window::dispose);
                puente.cerrar();
                registro.cerrar();
            });
            red.close();
        }
        System.out.println("Reintento de Jugar correcto: motivo visible, mismas tablas, una ventana y un enlace.");
    }

    private static List<Window> ventanas() {
        return Arrays.stream(Window.getWindows()).filter(w -> w instanceof VistaPartida && w.isDisplayable()).toList();
    }
}
