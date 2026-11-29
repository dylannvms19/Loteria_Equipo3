package Pruebas;
//
//import Comunicacion.IDispatcher;
//import Directorio.DireccionPar;
//import Directorio.DirectorioPares;
//import Mensajeria.DestinoLogico;
//import Mensajeria.Mensaje;
//import Mensajeria.Mensajeria;
//import Mensajeria.SerializadorMensajes;
//import Mensajeria.TipoMensaje;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//
///** Comprueba el destino lógico sin abrir puertos ni depender de Swing. */
//public class PruebaMensajeria {
//    private static int comprobaciones;
//
//    private static class TransportePrueba implements IDispatcher {
//        private final List<Integer> puertos = new ArrayList<Integer>();
//        private byte[] ultimo;
//        public void enviar(byte[] datos, String ip, int puerto) {
//            puertos.add(puerto);
//            ultimo = datos;
//        }
//        public void iniciar() { }
//        public void cerrar() { }
//    }
//
//    private static void comprobar(String nombre, boolean condicion) {
//        if (!condicion) { throw new AssertionError(nombre); }
//        comprobaciones++;
//        System.out.println("OK: " + nombre);
//    }
//
//    public static void main(String[] args) throws Exception {
//        DirectorioPares directorio = new DirectorioPares();
//        DireccionPar propia = new DireccionPar(1, "127.0.0.1", 6001);
//        directorio.agregar(propia);
//        directorio.agregar(new DireccionPar(2, "127.0.0.1", 6002));
//        directorio.agregar(new DireccionPar(3, "127.0.0.1", 6003));
//        DireccionPar central = new DireccionPar(0, "127.0.0.1", 5000);
//        directorio.setServidor(central);
//        directorio.agregar(central);
//        TransportePrueba transporte = new TransportePrueba();
//        SerializadorMensajes serializador = new SerializadorMensajes();
//        Mensajeria mensajeria = new Mensajeria(propia, transporte, directorio, serializador);
//        Mensaje marca = new Mensaje(TipoMensaje.MARCAR_CASILLA, 1, 1L, Arrays.asList("4"));
//
//        mensajeria.enviar(marca, DestinoLogico.otrosPares());
//        comprobar("Otros pares excluye al propio y al servidor", transporte.puertos.equals(Arrays.asList(6002, 6003)));
//        comprobar("El transporte recibe bytes que conservan el mensaje", serializador.deserializar(transporte.ultimo).getArgumentoEntero(0) == 4);
//        transporte.puertos.clear();
//        mensajeria.enviar(marca, DestinoLogico.jugador(2));
//        comprobar("Jugador envía solo al par solicitado", transporte.puertos.equals(Arrays.asList(6002)));
//        transporte.puertos.clear();
//        Mensaje consulta = new Mensaje(TipoMensaje.CONSULTAR_PARES, 1, 2L, Arrays.<String>asList());
//        mensajeria.enviar(consulta, DestinoLogico.servidor());
//        comprobar("Servidor usa la dirección central", transporte.puertos.equals(Arrays.asList(5000)));
//        transporte.puertos.clear();
//        boolean desconocido = false;
//        try { mensajeria.enviar(marca, DestinoLogico.jugador(99)); }
//        catch (IllegalStateException e) { desconocido = true; }
//        comprobar("No se envía a un jugador desconocido", desconocido && transporte.puertos.isEmpty());
//        boolean propio = false;
//        try { mensajeria.enviar(marca, DestinoLogico.jugador(1)); }
//        catch (IllegalArgumentException e) { propio = true; }
//        comprobar("No se reenvía al mismo jugador", propio && transporte.puertos.isEmpty());
//        directorio.setServidor(null);
//        boolean sinCentral = false;
//        try { mensajeria.enviar(consulta, DestinoLogico.servidor()); }
//        catch (IllegalStateException e) { sinCentral = true; }
//        comprobar("Falta de servidor configurado se informa", sinCentral && transporte.puertos.isEmpty());
//        System.out.println("MENSAJERIA: " + comprobaciones + " comprobaciones correctas.");
//    }
//}
