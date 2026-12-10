package Ensamblador;

import Comunicacion.IDispatcher;
import DTOS.*;
import DTOS.PeticionRegistroDTO.Operacion;
import Directorio.*;
import Dominio.IDominio;
import MVCRegistrarJugador.ControlRegistro;
import MVCRegistrarJugador.ModeloRegistro;
import Mensajeria.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

/** Comprueba las dos rutas públicas y un reintento tras perder la confirmación de publicación. */
final class PruebaRutaRegistro {
    static void ejecutar() throws Exception {
        var host = new DireccionPar(8, "localhost", 6101);
        var central = new DireccionPar(0, "localhost", 6100);
        var otro = new DireccionPar(9, "localhost", 6102);
        var local = new DirectorioPares();
        local.setServidor(central);
        local.agregar(otro);
        var serializador = new SerializadorMensajes();
        var servidor = new DirectorioPares();
        var operaciones = new ArrayList<Operacion>();
        class Salida implements IDispatcher {
            Mensaje ultimo;
            Consumer<String> fallo;

            public void enviar(byte[] datos, String ip, int puerto) {
                try {
                    ultimo = serializador.deserializar(datos);
                } catch (IOException e) {
                    throw new AssertionError(e);
                }
                var destino = ultimo.getContenido() instanceof PartidaDTO ? otro : central;
                exigir(destino.ip().equals(ip) && destino.puerto() == puerto, "Destino incorrecto");
            }

            public void enviarConAviso(byte[] datos, String ip, int puerto, Consumer<String> alFallar) {
                enviar(datos, ip, puerto);
                fallo = alFallar;
            }

            public void cerrar() { }
        }
        var salida = new Salida();
        var mensajeria = new Mensajeria(host, salida, local, serializador) {
            @Override public void enviar(PeticionRegistroDTO peticion) {
                operaciones.add(peticion.operacion());
                super.enviar(peticion);
            }
        };
        var modelo = new ModeloRegistro(IDominio.paraRegistro(host.idPar()), mensajeria);
        var control = new ControlRegistro(modelo, () -> { throw new AssertionError("Se abrió la demo"); });
        var ajustes = new ConfiguracionPartida(ConfiguracionPartida.Nivel.DIFICIL, ConfiguracionPartida.Nivel.FACIL, java.util.Set.of(JugadorDTO.Premio.CENTRO));
        var vencio = new CountDownLatch(1);
        try {
            mensajeria.attach(modelo);
            SwingUtilities.invokeAndWait(() -> {
                modelo.attach(consulta -> {
                    if (consulta.getEstado() == EstadoRegistro.CREADA && consulta.getAviso().contains("no respondió")) {
                        vencio.countDown();
                    }
                });
                control.registrar("Ana", "A");
            });
            var reserva = (PeticionRegistroDTO) salida.ultimo.getContenido();
            var respuesta = servidor.reservarAnfitrion(reserva.origen(), reserva.nombre(), reserva.avatar());
            mensajeria.recibir(serializador.serializar(new Mensaje(salida.ultimo.getId(), 0, respuesta)));
            SwingUtilities.invokeAndWait(() -> control.configurar(ajustes));
            var falloAnterior = salida.fallo;
            falloAnterior.accept("Conexión rechazada");
            SwingUtilities.invokeAndWait(() -> {
                exigir(modelo.getEstado() == EstadoRegistro.CREADA && modelo.getAviso().contains("Conexión rechazada"),
                        "La vista debe poder reintentar la publicación");
                control.configurar(ajustes);
            });
            falloAnterior.accept("Fallo tardío");
            var publicacion = (PeticionRegistroDTO) salida.ultimo.getContenido();
            servidor.confirmarPublicacion(publicacion.origen(), publicacion.ajustes()); // Se pierde la respuesta.
            exigir(vencio.await(10, TimeUnit.SECONDS), "Falta el aviso de tiempo de espera");
            SwingUtilities.invokeAndWait(() -> control.configurar(ConfiguracionPartida.PREDETERMINADA));
            var reintento = (PeticionRegistroDTO) salida.ultimo.getContenido();
            exigir(ajustes.equals(reintento.ajustes()), "El reintento debe publicar la configuración original");
            respuesta = servidor.confirmarPublicacion(reintento.origen(), reintento.ajustes());
            mensajeria.recibir(serializador.serializar(new Mensaje(salida.ultimo.getId(), 0, respuesta)));
            SwingUtilities.invokeAndWait(() -> exigir(modelo.getEstado() == EstadoRegistro.PUBLICADA, "Falta confirmación"));
            IMensajeria jugar = mensajeria;
            jugar.enviar(new PartidaDTO());
            exigir(salida.ultimo.getContenido() instanceof PartidaDTO && operaciones.equals(List.of(
                    Operacion.RESERVAR, Operacion.PUBLICAR, Operacion.PUBLICAR, Operacion.PUBLICAR)), "Ruta de envío incorrecta");
        } finally {
            mensajeria.detach(modelo);
            SwingUtilities.invokeAndWait(modelo::cerrar);
        }
    }

    private static void exigir(boolean cumple, String aviso) {
        if (!cumple) throw new AssertionError(aviso);
    }
}
