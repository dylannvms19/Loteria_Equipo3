package Ensamblador;

import Comunicacion.ComunicacionPartida;
import DTOS.*;
import DTOS.JugadorDTO.Avatar;
import DTOS.ConfiguracionPartida.Nivel;
import Directorio.*;
import Dominio.IDominio;
import MVCRegistrarJugador.*;
import MVC_JugarPartida.ModeloPartida;
import Mensajeria.*;
import java.util.List;
import java.util.concurrent.*;
import javax.swing.SwingUtilities;

public final class PruebaRegistro {
    private static void exigir(boolean cumple, String caso) {
        if (!cumple) throw new AssertionError(caso);
    }

    public static void main(String[] args) throws Exception {
        probarReserva();
        probarAvatarCompartido();
        probarSesionDemo();
        probarPublicacion();
        PruebaRutaRegistro.ejecutar();
        if (List.of(args).contains("--gui")) PruebaReintentoDemo.ejecutar();
        for (Nivel dificultad : Nivel.values()) probarBonche(dificultad);
        System.out.println("CU1 correcto: anfitrión y avatares exclusivos, publicación, reintento, cuatro asientos y bonche 5/3/1.");
    }

    private static void probarReserva() throws Exception {
        var central = new DirectorioPares();
        var a = new DireccionPar(8, "localhost", 6001);
        var b = new DireccionPar(17, "localhost", 6002);
        var inicio = new CyclicBarrier(2);
        try (var hilos = Executors.newFixedThreadPool(2)) {
            var ra = hilos.submit(() -> { inicio.await(); return central.reservarAnfitrion(a, Avatar.A.name(), Avatar.A); });
            var rb = hilos.submit(() -> { inicio.await(); return central.reservarAnfitrion(b, Avatar.B.name(), Avatar.B); });
            var estados = List.of(ra.get().estado(), rb.get().estado());
            exigir(estados.contains(EstadoRegistro.ANFITRION) && estados.contains(EstadoRegistro.EN_PREPARACION),
                    "Dos registros concurrentes deben obtener roles distintos");
            DireccionPar host = ra.get().anfitrion();
            DireccionPar invitado = host.equals(a) ? b : a;
            Avatar avatarInvitado = invitado.equals(a) ? Avatar.A : Avatar.B;
            exigir(rb.get().anfitrion().equals(host), "Ambos deben conocer el mismo anfitrión");
            var ajustes = new ConfiguracionPartida(Nivel.DIFICIL, Nivel.FACIL);
            exigir(central.confirmarPublicacion(invitado, ajustes).estado() == EstadoRegistro.ERROR, "Publicación ajena");
            exigir(central.reservarAnfitrion(invitado, avatarInvitado.name(), avatarInvitado).estado() == EstadoRegistro.EN_PREPARACION, "Aún en preparación");
            exigir(central.confirmarPublicacion(host, ajustes).estado() == EstadoRegistro.PUBLICADA, "Confirmación");
            var disponible = central.reservarAnfitrion(invitado, avatarInvitado.name(), avatarInvitado);
            exigir(disponible.estado() == EstadoRegistro.DISPONIBLE && ajustes.equals(disponible.ajustes()), "Disponibilidad con ajustes");
        }
    }

    private static void probarAvatarCompartido() throws Exception {
        var central = new DirectorioPares();
        var a = new DireccionPar(11, "localhost", 6101);
        var b = new DireccionPar(11, "localhost", 6102);
        var inicio = new CyclicBarrier(2);
        try (var hilos = Executors.newFixedThreadPool(2)) {
            var ra = hilos.submit(() -> { inicio.await(); return central.reservarAnfitrion(a, Avatar.A.name(), Avatar.A); });
            var rb = hilos.submit(() -> { inicio.await(); return central.reservarAnfitrion(b, Avatar.A.name(), Avatar.A); });
            var primero = ra.get();
            var segundo = rb.get();
            var host = primero.anfitrion();
            var invitado = a.equals(host) ? b : a;
            var rechazo = a.equals(host) ? segundo : primero;
            exigir(rechazo.estado() == EstadoRegistro.ERROR && rechazo.aviso().contains("ocupado")
                    && central.tamano() == 1, "Un solo registro gana el avatar");
            exigir(central.reservarAnfitrion(host, Avatar.A.name(), Avatar.A).estado() == EstadoRegistro.ANFITRION,
                    "El titular puede repetir su reserva");
            central.confirmarPublicacion(host, ConfiguracionPartida.PREDETERMINADA);
            exigir(central.prepararDemo(host).participantes().isEmpty(), "El rechazo no ocupa asiento");
            var reintento = central.reservarAnfitrion(invitado, Avatar.B.name(), Avatar.B);
            exigir(reintento.estado() == EstadoRegistro.DISPONIBLE && reintento.idRegistrado() != host.idPar()
                    && central.tamano() == 2, "El mismo par puede reintentar con otro avatar");
        }
    }

    private static void probarSesionDemo() {
        var central = new DirectorioPares();
        var host = new DireccionPar(41, "127.0.0.1", 4100);
        central.reservarAnfitrion(host, Avatar.A.name(), Avatar.A);
        central.confirmarPublicacion(host, ConfiguracionPartida.PREDETERMINADA);
        var espera = central.prepararDemo(host);
        exigir(espera.participantes().isEmpty() && espera.aviso().contains("Esperando"), "Esperar al segundo registro");

        // Forzar una colisión de propuestas y simular que se pierde la primera respuesta.
        var propuesta = new DireccionPar(41, "127.0.0.1", 4101);
        int id = central.reservarAnfitrion(propuesta, Avatar.B.name(), Avatar.B).idRegistrado();
        exigir(id > 0 && id != host.idPar() && central.reservarAnfitrion(propuesta, Avatar.B.name(), Avatar.B).idRegistrado() == id,
                "Identidad única y estable al reintentar");
        var invitado = new DireccionPar(id, propuesta.ip(), propuesta.puerto());
        exigir(central.reservarAnfitrion(invitado, Avatar.B.name(), Avatar.B).idRegistrado() == id, "Identidad confirmada");
        var tercero = new DireccionPar(95, "127.0.0.1", 4102);
        var cuarto = new DireccionPar(19, "127.0.0.1", 4103);
        central.reservarAnfitrion(tercero, Avatar.C.name(), Avatar.C);
        central.reservarAnfitrion(cuarto, Avatar.D.name(), Avatar.D);
        var grupo = List.of(host, invitado, tercero, cuarto);
        var primero = central.prepararDemo(invitado);
        exigir(primero.participantes().stream().map(SesionDemoDTO.Asiento::direccion).toList().equals(grupo), "Cuatro registros reales en la sesión");
        var tardio = new DireccionPar(7, "127.0.0.1", 4104);
        exigir(central.reservarAnfitrion(tardio, Avatar.C.name(), Avatar.C).aviso().contains("Todos los avatares"), "Cuatro avatares ocupados");
        for (var par : grupo) exigir(central.prepararDemo(par).equals(primero), "Lista común congelada");
        exigir(central.prepararDemo(tardio).participantes().isEmpty(), "No crear otra lista para el quinto par");

        central.salir(propuesta);
        central.salir(invitado);
        exigir(central.tamano() == 3 && primero.equals(central.prepararDemo(host)), "Salida repetida y grupo conservado");
        central.salir(host);
        exigir(central.confirmarPublicacion(host, ConfiguracionPartida.PREDETERMINADA).estado() == EstadoRegistro.ERROR,
                "El anfitrión que salió no publica");
        exigir(central.reservarAnfitrion(tercero, "C", Avatar.C).estado() == EstadoRegistro.DISPONIBLE,
                "La salida del anfitrión conserva la publicación sin transferir su rol");
        central.salir(tercero);
        central.salir(cuarto);
        exigir(central.tamano() == 0 && central.reservarAnfitrion(tardio, "Nueva", Avatar.A).estado() == EstadoRegistro.ANFITRION,
                "La última salida libera la sesión");

        var dos = new DirectorioPares();
        dos.reservarAnfitrion(host, Avatar.A.name(), Avatar.A);
        dos.reservarAnfitrion(invitado, Avatar.B.name(), Avatar.B);
        dos.confirmarPublicacion(host, ConfiguracionPartida.PREDETERMINADA);
        var pareja = dos.prepararDemo(host);
        dos.reservarAnfitrion(tercero, Avatar.C.name(), Avatar.C);
        exigir(pareja.participantes().size() == 2 && pareja.equals(dos.prepararDemo(invitado))
                && dos.prepararDemo(tercero).participantes().isEmpty(), "Alta posterior al inicio con dos pares");
    }

    private static void probarPublicacion() throws Exception {
        var host = new DireccionPar(8, "localhost", 6001);
        var dominio = IDominio.paraRegistro(8);
        class Salida implements ISalidaRegistro {
            int registros;
            int publicaciones;
            int idConfirmado = -1;
            @Override public boolean esSolicitudPendiente(int id) { return id == registros + publicaciones; }
            @Override public void confirmarIdRegistro(int id) { idConfirmado = id; }
            @Override public void solicitarRegistro(String nombre, Avatar avatar) { registros++; }
            @Override public void publicarPartida(ConfiguracionPartida ajustes) { publicaciones++; }
        }
        var salida = new Salida();
        var modelo = new ModeloRegistro(dominio, salida);
        var demo = new java.util.concurrent.atomic.AtomicInteger();
        var control = new ControlRegistro(modelo);
        control.conectarUnirse(new MVC_SolicitarUnirse.ControlUnirse(
                new MVC_SolicitarUnirse.ModeloUnirse(dominio, new Comunicacion.ComunicacionUnirse(null), new JugadorDTO())) {
            @Override public void iniciar() { demo.incrementAndGet(); }
        });
        try {
            SwingUtilities.invokeAndWait(() -> {
                control.registrar(" ", "A");
                exigir(modelo.getAviso().contains("nombre") && salida.registros == 0, "Rechazar nombre localmente");
                control.registrar("Ana", null);
                exigir(modelo.getAviso().contains("avatar") && salida.registros == 0, "Rechazar avatar localmente");
                control.registrar("Ana", "B");
                exigir(salida.registros == 1, "Registro válido");
            });
            responder(modelo, new RespuestaRegistroDTO(EstadoRegistro.ANFITRION, host, null, "Configurar", 0));
            SwingUtilities.invokeAndWait(() -> {
                exigir(modelo.getEstado() == EstadoRegistro.ERROR && modelo.getAviso().contains("identidad")
                        && salida.idConfirmado == -1, "Un ID rechazado permite registrar de nuevo");
                control.registrar("Ana", "B");
            });
            responder(modelo, new RespuestaRegistroDTO(EstadoRegistro.ANFITRION, host, null, "Configurar", host.idPar()));
            exigir(salida.idConfirmado == host.idPar(), "ID confirmado antes de configurar");
            SwingUtilities.invokeAndWait(() -> {
                control.configurar(null);
                exigir(modelo.getEstado() == EstadoRegistro.ANFITRION && salida.publicaciones == 0, "Ajuste inválido");
                control.configurar(new ConfiguracionPartida(Nivel.DIFICIL, Nivel.FACIL));
                control.continuarDemo();
                exigir(modelo.getEstado() == EstadoRegistro.PUBLICANDO && demo.get() == 0, "Esperar confirmación");
                exigir(dominio.getEstado().getCartasGritadas().isEmpty() && dominio.jalarCarta() == null, "Partida creada en espera");
                try {
                    dominio.crearPartida(modelo.getAjustes());
                    throw new AssertionError("Se creó la partida dos veces");
                } catch (IllegalStateException esperado) {
                    exigir(esperado.getMessage().contains("Ya existe"), "Motivo al crear dos veces");
                }
            });
            responder(modelo, new RespuestaRegistroDTO(EstadoRegistro.ERROR, host, null, "Reintenta", host.idPar()));
            SwingUtilities.invokeAndWait(() -> {
                control.configurar(new ConfiguracionPartida(Nivel.INTERMEDIO, Nivel.INTERMEDIO));
                exigir(salida.publicaciones == 2 && modelo.getAjustes().intervaloMs() == 6000, "Republicar la misma partida");
            });
            responder(modelo, new RespuestaRegistroDTO(EstadoRegistro.PUBLICADA, host, modelo.getAjustes(), "Publicada", host.idPar()));
            SwingUtilities.invokeAndWait(control::continuarDemo);
            exigir(demo.get() == 1, "Puente tras confirmación");
        } finally {
            SwingUtilities.invokeAndWait(modelo::cerrar);
        }
    }

    private static void responder(ModeloRegistro modelo, RespuestaRegistroDTO respuesta) throws Exception {
        modelo.update(new IConsultaMensaje() {
            public int getRemitente() { return 0; }
            public RespuestaRegistroDTO getRespuestaRegistro() { return respuesta; }
            public PartidaDTO getPartida() { return null; }
        });
        SwingUtilities.invokeAndWait(() -> {});
    }

    private static void probarBonche(Nivel nivel) throws Exception {
        var ajustes = new ConfiguracionPartida(nivel, Nivel.FACIL);
        var host = IDominio.paraRegistro(8);
        var invitado = IDominio.paraRegistro(3);
        host.registrarJugador("Ana", "B");
        invitado.registrarJugador("Luis", "D");
        host.crearPartida(ajustes);
        var ids = List.of(new IDominio.Participante(8, "Ana", Avatar.B), new IDominio.Participante(3, "Luis", Avatar.D),
                new IDominio.Participante(17, "Luz", Avatar.A), new IDominio.Participante(31, "Eva", Avatar.C));
        host.prepararDemo(ids, 8, ajustes);
        invitado.prepararDemo(ids, 8, ajustes);
        var modelo = new ModeloPartida(invitado, new ComunicacionPartida(), 3);
        exigir(modelo.getNombreLocal().equals("Luis") && modelo.getAvatarLocal().equals("D"),
                "Perfil propio al abrir Jugar");
        for (var jugador : modelo.getJugadores()) {
            var perfil = ids.stream().filter(p -> p.id() == jugador.getId()).findFirst().orElseThrow();
            exigir(perfil.nombre().equals(jugador.getNombre()) && perfil.avatar().name().equals(jugador.getAvatar()),
                    "Las miniaturas ya tienen nombre y avatar antes del primer canto");
        }
        int maximo = switch (nivel) { case FACIL -> 5; case INTERMEDIO -> 3; case DIFICIL -> 1; };
        exigir(modelo.getCartasGritadas().isEmpty() && invitado.jalarCarta() == null, "Invitado sin baraja");
        for (int i = 1; i <= 8; i++) {
            host.jalarCarta();
            var foto = host.getEstado();
            modelo.actualizar(foto);
            var visibles = modelo.getCartasGritadas().stream().map(CartaDTO::getId).toList();
            var historial = invitado.getEstado().getCartasGritadas();
            exigir(visibles.equals(historial.subList(Math.max(0, i - maximo), i).stream().map(CartaDTO::getId).toList())
                    && historial.size() == i, "Bonche visible e historial íntegro " + nivel);
        }
        // Encuentra una carta del tablero que ya haya salido y espera a que deje de ser visible.
        int posicion = -1;
        while (posicion < 0) {
            var historial = invitado.getEstado().getCartasGritadas().stream().map(CartaDTO::getId).toList();
            var visibles = modelo.getCartasGritadas().stream().map(CartaDTO::getId).toList();
            var tabla = modelo.getCartasTabla();
            for (int i = 0; i < tabla.size(); i++) {
                int id = tabla.get(i).getId();
                if (historial.contains(id) && !visibles.contains(id)) {
                    posicion = i;
                    break;
                }
            }
            if (posicion < 0) {
                exigir(host.jalarCarta() != null, "Carta del tablero en el historial");
                modelo.actualizar(host.getEstado());
            }
        }
        exigir(invitado.marcarCasilla(3, posicion), "Una carta oculta del bonche todavía se puede marcar");
        exigir(new ConfiguracionPartida(nivel, Nivel.INTERMEDIO).intervaloMs() == 5000
                && new ConfiguracionPartida(nivel, Nivel.DIFICIL).intervaloMs() == 3000, "Velocidades independientes");
    }
}
