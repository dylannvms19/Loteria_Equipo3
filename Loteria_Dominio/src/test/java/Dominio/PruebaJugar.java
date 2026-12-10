package Dominio;

import DTOS.JugadorDTO;
import DTOS.JugadorDTO.Premio;
import DTOS.PartidaDTO;
import DTOS.CartaDTO;
import Mensajeria.Mensaje;
import Mensajeria.SerializadorMensajes;
import java.util.List;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public final class PruebaJugar {

    private static final int ANA = 1;
    private static final int BETO = 2;

    public static void main(String[] args) throws Exception {
        validarMarcasYAgotarBaraja();
        reconciliarPremios();
        finalizarConBuenas();
        propagarAbandono();
        incorporarFotoSinRevalidar();
        marcaDeUnaFotoAtrasada();
        agotamientoEnInvitado();
        premiosConfigurados();
        System.out.println("8 pruebas de Jugar pasaron.");
    }

    private static void premiosConfigurados() throws Exception {
        var host = IDominio.paraRegistro(ANA);
        var invitado = IDominio.paraRegistro(BETO);
        host.registrarJugador("Ana", "A");
        invitado.registrarJugador("Beto", "B");
        var nivel = DTOS.ConfiguracionPartida.Nivel.INTERMEDIO;
        var soloBuenas = new DTOS.ConfiguracionPartida(nivel, nivel, Set.of());
        verificar(soloBuenas.premios().equals(Set.of(Premio.BUENAS)), "Se permite configurar solo Buenas");
        var ajustes = new DTOS.ConfiguracionPartida(nivel, nivel, Set.of(Premio.CENTRO));
        host.crearPartida(ajustes);
        var perfiles = List.of(new IDominio.Participante(ANA, "Ana", JugadorDTO.Avatar.A),
                new IDominio.Participante(BETO, "Beto", JugadorDTO.Avatar.B));
        host.prepararDemo(perfiles, ANA, ajustes);
        invitado.prepararDemo(perfiles, ANA, copiarPorRed(host.getEstado()).getConfiguracion());
        // La foto de prueba deja una fila y el centro completos para ambos reclamos.
        var foto = host.getEstado();
        for (var j : foto.getJugadores()) {
            for (int pos : List.of(0, 1, 2, 3, 5, 6, 9, 10)) j.getCasillasMarcadas()[pos] = true;
            j.setPremios(Set.of(Premio.CHORRO));
        }
        host.incorporarEstadoRemoto(foto);
        invitado.incorporarEstadoRemoto(copiarPorRed(foto));
        verificar(!host.reclamarPremio(ANA, Premio.CHORRO) && !invitado.reclamarPremio(BETO, Premio.CHORRO), "Chorro deshabilitado");
        verificar(jugador(host, ANA).getPuntaje() == 0 && jugador(invitado, BETO).getPuntaje() == 0, "Sin puntos locales ni remotos");
        verificar(invitado.reclamarPremio(BETO, Premio.CENTRO), "Centro habilitado");
        host.incorporarEstadoRemoto(copiarPorRed(invitado.getEstado()));
        verificar(jugador(host, BETO).getPuntaje() == 30 && jugador(invitado, BETO).getPuntaje() == 30, "Centro conserva su puntaje");
    }

    private static IDominio partida(boolean anfitrion) {
        return new FachadaDominio(List.of(new Jugador(1, "Ana", 0), new Jugador(2, "Beto", 0)), anfitrion, new Random(7));
    }

    private static void validarMarcasYAgotarBaraja() throws CartaNoGritadaException {
        IDominio juego = partida(true);
        verificar(!juego.marcarCasilla(ANA, -1), "Posición inválida");
        verificarCartaNoGritada(juego, ANA, 0);
        verificar(!juego.reclamarPremio(ANA, Premio.CHORRO), "Patrón incompleto");
        marcar(juego, ANA, 0);
        verificar(!juego.marcarCasilla(ANA, 0), "Marca repetida");
        while (juego.getEstado().isHayCartas()) {
            juego.jalarCarta();
        }
        verificar(juego.isFinalizada(), "Cierre al agotar la baraja");
        verificar(juego.getEstado().getCartasGritadas().stream().map(CartaDTO::getId).distinct().count() == 54,
                "Cada carta sale una vez");
    }

    private static void reconciliarPremios() throws Exception {
        IDominio primero = partida(true);
        IDominio segundo = partida(false);
        marcar(primero, ANA, 0, 3, 12, 15);
        for (int posicion : List.of(0, 3, 12, 15)) {
            cantarHasta(primero, jugador(segundo, BETO).getCartasTabla().get(posicion).getId());
        }
        segundo.incorporarEstadoRemoto(copiarPorRed(primero.getEstado()));
        for (int posicion : List.of(0, 3, 12, 15)) {
            verificar(segundo.marcarCasilla(BETO, posicion), "Marca del invitado");
        }
        verificar(primero.reclamarPremio(ANA, Premio.CUATRO_ESQUINAS), "Premio de Ana");
        verificar(segundo.reclamarPremio(BETO, Premio.CUATRO_ESQUINAS), "Premio de Beto");
        PartidaDTO fotoAna = copiarPorRed(primero.getEstado());
        PartidaDTO fotoBeto = copiarPorRed(segundo.getEstado());
        CartaDTO cantoNuevo = primero.jalarCarta();
        primero.incorporarEstadoRemoto(fotoBeto);
        verificar(primero.getEstado().getCartaActual().getId() == cantoNuevo.getId(), "Premio con canto anterior");
        verificar(jugador(primero, BETO).getCasillasMarcadas()[12], "Marca incorporada con el premio");
        segundo.incorporarEstadoRemoto(fotoAna);
        int cartas = segundo.getEstado().getCartasGritadas().size();
        CartaDTO ultima = segundo.getEstado().getCartaActual();
        segundo.incorporarEstadoRemoto(fotoAna);
        segundo.incorporarEstadoRemoto(fotoBeto);
        for (IDominio juego : List.of(primero, segundo)) {
            verificar(jugador(juego, ANA).getPuntaje() == 20 && jugador(juego, BETO).getPuntaje() == 0, "Un premio para el id menor");
            verificar(jugador(juego, ANA).getCasillasMarcadas()[15] && jugador(juego, BETO).getCasillasMarcadas()[15],
                    "Marcas de ambos jugadores");
        }
        verificar(segundo.getEstado().getCartasGritadas().size() == cartas && segundo.getEstado().getCartaActual().getId() == ultima.getId(),
                "Las fotos repetidas conservan el bonche y la carta actual");
    }

    private static void finalizarConBuenas() throws Exception {
        IDominio origen = partida(true);
        IDominio destino = partida(false);
        PartidaDTO inicial = origen.getEstado();
        marcar(origen, ANA, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15);
        verificar(origen.reclamarPremio(ANA, Premio.CHORRO), "Premio por fila");
        verificar(origen.reclamarPremio(ANA, Premio.CENTRO), "Premio por centro");
        verificar(origen.reclamarPremio(ANA, Premio.BUENAS), "Premio por tablero");
        PartidaDTO finalizada = copiarPorRed(origen.getEstado());
        destino.incorporarEstadoRemoto(finalizada);
        destino.incorporarEstadoRemoto(inicial);
        destino.incorporarEstadoRemoto(finalizada);
        verificar(destino.isFinalizada() && jugador(destino, ANA).getPuntaje() == 140, "Cierre y puntaje remoto");
        verificar(destino.getEstado().getAviso().contains("Ana") && jugador(destino, ANA).getCasillasMarcadas()[15],
                "Aviso de victoria y marcas remotas");
    }

    private static void propagarAbandono() throws Exception {
        IDominio origen = partida(true);
        IDominio destino = partida(false);
        for (int posicion : List.of(0, 3, 12, 15)) {
            cantarHasta(origen, jugador(destino, BETO).getCartasTabla().get(posicion).getId());
        }
        destino.incorporarEstadoRemoto(copiarPorRed(origen.getEstado()));
        for (int posicion : List.of(0, 3, 12, 15)) {
            verificar(destino.marcarCasilla(BETO, posicion), "El invitado completa las cuatro esquinas");
        }
        verificar(destino.reclamarPremio(BETO, Premio.CUATRO_ESQUINAS), "Reclamo local del invitado");
        verificar(destino.abandonarPartida(BETO), "Abandono del invitado");
        CartaDTO nueva = origen.jalarCarta();
        origen.incorporarEstadoRemoto(copiarPorRed(destino.getEstado()));
        destino.incorporarEstadoRemoto(copiarPorRed(origen.getEstado()));
        for (IDominio par : List.of(origen, destino)) {
            PartidaDTO foto = par.getEstado();
            verificar(foto.isFinalizada() && foto.isHayCartas(), "Cierre por abandono con cartas pendientes");
            verificar(jugador(par, BETO).getPuntaje() == 20, "Se conserva el premio de la foto atrasada");
            verificar(!jugador(par, BETO).isActivo() && foto.getCartaActual().getId() == nueva.getId(),
                    "Se conserva tanto el abandono como el canto más reciente");
        }
    }

    private static void incorporarFotoSinRevalidar() throws Exception {
        IDominio destino = partida(false);
        PartidaDTO foto = destino.getEstado();
        JugadorDTO ana = foto.getJugadores().getFirst();
        ana.getCasillasMarcadas()[0] = true;
        ana.setPremios(Set.of(Premio.CENTRO));
        ana.setPuntaje(30);
        ana.setConfirmarInicio(true);
        ana.setActivo(false);

        PartidaDTO remota = copiarPorRed(foto);
        JugadorDTO recibida = remota.getJugadores().getFirst();
        verificar(!recibida.isActivo() && recibida.getPremios().equals(Set.of(Premio.CENTRO))
                && recibida.isConfirmarInicio(), "El serializador conserva los campos del jugador");
        destino.incorporarEstadoRemoto(remota);
        destino.incorporarEstadoRemoto(remota);
        verificar(jugador(destino, ANA).getCasillasMarcadas()[0] && jugador(destino, ANA).getPuntaje() == 30
                && destino.getEstado().getCartasGritadas().isEmpty(), "Aplica la foto sin revalidar ni duplicar puntos");

        recibida.setCartasTabla(List.of());
        try {
            destino.incorporarEstadoRemoto(remota);
            throw new AssertionError("Aceptó un tablero distinto");
        } catch (IllegalArgumentException esperado) {
            verificar(jugador(destino, ANA).getPuntaje() == 30, "Rechaza el tablero antes de aplicar la foto");
        }
    }

    private static void marcaDeUnaFotoAtrasada() throws Exception {
        IDominio anfitrion = partida(true);
        IDominio invitado = partida(false);
        verificar(invitado.jalarCarta() == null, "El invitado no puede extraer una carta");
        var tabla = jugador(invitado, BETO).getCartasTabla();
        var ids = tabla.stream().map(CartaDTO::getId).toList();
        CartaDTO cantada;
        do {
            cantada = anfitrion.jalarCarta();
        } while (!ids.contains(cantada.getId()));
        int posicion = ids.indexOf(cantada.getId());
        anfitrion.jalarCarta();
        PartidaDTO anterior = copiarPorRed(anfitrion.getEstado());
        invitado.incorporarEstadoRemoto(anterior);
        verificar(invitado.getEstado().getCartaActual().getId() != cantada.getId()
                && invitado.marcarCasilla(BETO, posicion), "Marca una carta del bonche anterior a la actual");
        int sinGritar = 0;
        while (fueGritada(anterior, ids.get(sinGritar))) {
            sinGritar++;
        }
        verificarCartaNoGritada(invitado, BETO, sinGritar);
        var marca = copiarPorRed(invitado.getEstado());
        CartaDTO nueva = anfitrion.jalarCarta();
        var antesDeMarca = anfitrion.getEstado();
        anfitrion.incorporarEstadoRemoto(marca);
        anfitrion.incorporarEstadoRemoto(marca);
        verificar(jugador(anfitrion, BETO).getCasillasMarcadas()[posicion], "El anfitrión incorpora la marca atrasada");
        verificar(anfitrion.getEstado().getCartaActual().getId() == nueva.getId()
                && anfitrion.getEstado().getCartasGritadas().size() == antesDeMarca.getCartasGritadas().size(),
                "La marca atrasada conserva el canto nuevo");
        CartaDTO siguiente = anfitrion.jalarCarta();
        verificar(!fueGritada(antesDeMarca, siguiente.getId())
                && anfitrion.getEstado().getCartasGritadas().size() == antesDeMarca.getCartasGritadas().size() + 1,
                "La siguiente extracción avanza una vez");

        IDominio otroInvitado = partida(false);
        otroInvitado.incorporarEstadoRemoto(antesDeMarca);
        otroInvitado.incorporarEstadoRemoto(marca);
        verificar(jugador(otroInvitado, BETO).getCasillasMarcadas()[posicion]
                && otroInvitado.getEstado().getCartaActual().getId() == nueva.getId(),
                "La réplica también integra la marca atrasada sin retroceder");
    }

    private static void agotamientoEnInvitado() throws Exception {
        IDominio anfitrion = partida(true);
        IDominio invitado = partida(false);
        anfitrion.jalarCarta();
        PartidaDTO primera = copiarPorRed(anfitrion.getEstado());
        while (anfitrion.getEstado().isHayCartas()) {
            anfitrion.jalarCarta();
        }
        PartidaDTO ultima = copiarPorRed(anfitrion.getEstado());
        for (PartidaDTO foto : List.of(primera, ultima, ultima, primera)) {
            invitado.incorporarEstadoRemoto(foto);
        }
        PartidaDTO recibida = invitado.getEstado();
        var historial = recibida.getCartasGritadas().stream().map(CartaDTO::getId).toList();
        verificar(historial.equals(ultima.getCartasGritadas().stream().map(CartaDTO::getId).toList())
                && new HashSet<>(historial).size() == 54, "Historial completo, ordenado y sin duplicados");
        verificar(recibida.getCartaActual().getId() == ultima.getCartaActual().getId()
                && !recibida.isHayCartas() && recibida.isFinalizada(), "Una foto atrasada no reabre ni cambia el canto");
    }

    private static void verificarCartaNoGritada(IDominio dominio, int id, int posicion) {
        try {
            dominio.marcarCasilla(id, posicion);
            throw new AssertionError("La fachada debe propagar CartaNoGritadaException");
        } catch (CartaNoGritadaException esperada) {
            verificar(!jugador(dominio, id).getCasillasMarcadas()[posicion], "El rechazo conserva la casilla");
        }
    }

    private static boolean fueGritada(PartidaDTO foto, int id) {
        return foto.getCartasGritadas().stream().anyMatch(c -> c.getId() == id);
    }

    private static void cantarHasta(IDominio anfitrion, int id) {
        while (!fueGritada(anfitrion.getEstado(), id)) {
            verificar(anfitrion.jalarCarta() != null, "Extracción disponible");
        }
    }

    private static void marcar(IDominio juego, int jugador, int... posiciones) throws CartaNoGritadaException {
        for (int posicion : posiciones) {
            int id = jugador(juego, jugador).getCartasTabla().get(posicion).getId();
            cantarHasta(juego, id);
            verificar(juego.marcarCasilla(jugador, posicion), "Marca válida");
        }
    }

    private static JugadorDTO jugador(IDominio juego, int id) {
        return juego.getEstado().getJugadores().stream().filter(j -> j.getId() == id).findFirst().orElseThrow();
    }

    private static PartidaDTO copiarPorRed(PartidaDTO foto) throws Exception {
        SerializadorMensajes serializador = new SerializadorMensajes();
        byte[] datos = serializador.serializar(new Mensaje(1, 2, foto));
        return serializador.deserializar(datos).getPartida();
    }

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }
}
