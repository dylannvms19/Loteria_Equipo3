package Dominio;

import DTOS.JugadorDTO;
import DTOS.JugadorDTO.Premio;
import DTOS.PartidaDTO;
import Dominio.Partida.MetodoVictoria;
import Mensajeria.Mensaje;
import Mensajeria.SerializadorMensajes;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class PruebaJugar {

    private static final Jugador ANA = new Jugador(1, "Ana", 0);
    private static final Jugador BETO = new Jugador(2, "Beto", 0);

    public static void main(String[] args) throws Exception {
        validarMarcasYAgotarBaraja();
        reconciliarPremios();
        finalizarConBuenas();
        propagarAbandono();
        incorporarFotoSinRevalidar();
        System.out.println("5 pruebas de Jugar pasaron.");
    }

    private static IDominio partida() {
        return new FachadaDominio(List.of(new Jugador(1, "Ana", 0), new Jugador(2, "Beto", 0)), new Random(7));
    }

    private static void validarMarcasYAgotarBaraja() {
        IDominio juego = partida();
        verificar(!juego.marcarCasilla(ANA, -1), "Posición inválida");
        verificar(!juego.marcarCasilla(ANA, 0), "Carta sin gritar");
        verificar(!juego.reclamarPremio(ANA, MetodoVictoria.CHORRO), "Patrón incompleto");
        marcar(juego, ANA, 0);
        verificar(!juego.marcarCasilla(ANA, 0), "Marca repetida");
        while (juego.hayCartas()) {
            juego.jalarCarta();
        }
        verificar(juego.isFinalizada(), "Cierre al agotar la baraja");
        verificar(juego.getCartasGritadas().stream().map(Carta::getIdCarta).distinct().count() == 54,
                "Cada carta sale una vez");
    }

    private static void reconciliarPremios() throws Exception {
        IDominio primero = partida();
        IDominio segundo = partida();
        marcar(primero, ANA, 0, 3, 12, 15);
        marcar(segundo, BETO, 0, 3, 12, 15);
        verificar(primero.reclamarPremio(ANA, MetodoVictoria.CUATRO_ESQUINAS), "Premio de Ana");
        verificar(segundo.reclamarPremio(BETO, MetodoVictoria.CUATRO_ESQUINAS), "Premio de Beto");
        PartidaDTO fotoAna = copiarPorRed(primero.getEstado());
        PartidaDTO fotoBeto = copiarPorRed(segundo.getEstado());
        primero.incorporarEstadoRemoto(fotoBeto);
        segundo.incorporarEstadoRemoto(fotoAna);
        int cartas = segundo.getCartasGritadas().size();
        Carta ultima = segundo.getCartaActual();
        segundo.incorporarEstadoRemoto(fotoAna);
        segundo.incorporarEstadoRemoto(fotoBeto);
        for (IDominio juego : List.of(primero, segundo)) {
            verificar(juego.getPuntaje(ANA) == 20 && juego.getPuntaje(BETO) == 0, "Un premio para el id menor");
            verificar(juego.getCasillasMarcadas(ANA)[15] && juego.getCasillasMarcadas(BETO)[15],
                    "Marcas de ambos jugadores");
        }
        verificar(segundo.getCartasGritadas().size() == cartas && segundo.getCartaActual().equals(ultima),
                "Las fotos repetidas conservan el bonche y la carta actual");
    }

    private static void finalizarConBuenas() throws Exception {
        IDominio origen = partida();
        IDominio destino = partida();
        PartidaDTO inicial = origen.getEstado();
        marcar(origen, ANA, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15);
        verificar(origen.reclamarPremio(ANA, MetodoVictoria.CHORRO), "Premio por fila");
        verificar(origen.reclamarPremio(ANA, MetodoVictoria.CENTRO), "Premio por centro");
        verificar(origen.reclamarPremio(ANA, MetodoVictoria.BUENAS), "Premio por tablero");
        PartidaDTO finalizada = copiarPorRed(origen.getEstado());
        destino.incorporarEstadoRemoto(finalizada);
        destino.incorporarEstadoRemoto(inicial);
        destino.incorporarEstadoRemoto(finalizada);
        verificar(destino.isFinalizada() && destino.getPuntaje(ANA) == 140, "Cierre y puntaje remoto");
        verificar(destino.getAviso().contains("Ana") && destino.getCasillasMarcadas(ANA)[15],
                "Aviso de victoria y marcas remotas");
    }

    private static void propagarAbandono() throws Exception {
        IDominio origen = partida();
        IDominio destino = partida();
        origen.abandonarPartida(BETO);
        destino.incorporarEstadoRemoto(copiarPorRed(origen.getEstado()));
        verificar(destino.isFinalizada() && !destino.getJugadores().get(1).isActivo(), "Cierre por abandono");
    }

    private static void incorporarFotoSinRevalidar() throws Exception {
        IDominio destino = partida();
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
        verificar(destino.getCasillasMarcadas(ANA)[0] && destino.getPuntaje(ANA) == 30
                && destino.getCartasGritadas().isEmpty(), "Aplica la foto sin revalidar ni duplicar puntos");

        recibida.setCartasTabla(List.of());
        try {
            destino.incorporarEstadoRemoto(remota);
            throw new AssertionError("Aceptó un tablero distinto");
        } catch (IllegalArgumentException esperado) {
            verificar(destino.getPuntaje(ANA) == 30, "Rechaza el tablero antes de aplicar la foto");
        }
    }

    private static void marcar(IDominio juego, Jugador jugador, int... posiciones) {
        for (int posicion : posiciones) {
            juego.registrarCartaGritada(juego.getCartasTabla(jugador).get(posicion).getIdCarta());
            verificar(juego.marcarCasilla(jugador, posicion), "Marca válida");
        }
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
