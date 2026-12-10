package MVCRegistrarJugador;

import DTOS.*;
import Dominio.IDominio;
import Mensajeria.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public final class ModeloRegistro implements IModeloRegistro, IReceptorMensaje {
    private final IDominio dominio;
    private final ISalidaRegistro salida;
    private final List<IVistaRegistro> vistas = new ArrayList<>();
    private final Timer espera;
    private EstadoRegistro estado = EstadoRegistro.INICIAL;
    private String aviso = "Elige un avatar y escribe tu nombre.";
    private ConfiguracionPartida ajustes;
    private int idAnfitrion;
    private Directorio.DireccionPar direccionAnfitrion;
    private String nombreLocal = "";
    private String avatarLocal = "A";
    private boolean cerrado;

    public ModeloRegistro(IDominio dominio, ISalidaRegistro salida) {
        this.dominio = dominio;
        this.salida = salida;
        espera = new Timer(6000, e -> fallo("El Directorio no respondió. Comprueba que está en ejecución y reintenta."));
        espera.setRepeats(false);
    }

    @Override public EstadoRegistro getEstado() { return estado; }
    @Override public String getAviso() { return aviso; }
    public ConfiguracionPartida getAjustes() { return ajustes; }
    public int getIdAnfitrion() { return idAnfitrion; }
    public Directorio.DireccionPar getDireccionAnfitrion() { return direccionAnfitrion; }
    public String getNombreLocal() { return nombreLocal; }
    public String getAvatarLocal() { return avatarLocal; }

    public void attach(IVistaRegistro vista) {
        if (!vistas.contains(vista)) vistas.add(vista);
    }
    public void detach(IVistaRegistro vista) { vistas.remove(vista); }

    private void notificar(EstadoRegistro siguiente, String mensaje) {
        estado = siguiente;
        aviso = mensaje;
        for (var vista : List.copyOf(vistas)) vista.update(this);
    }

    public void registrar(String nombre, String avatar) {
        if (cerrado || (estado != EstadoRegistro.INICIAL && estado != EstadoRegistro.ERROR
                && estado != EstadoRegistro.EN_PREPARACION)) return;
        try {
            dominio.registrarJugador(nombre, avatar);
            this.nombreLocal = nombre.strip();
            this.avatarLocal = avatar;
            esperarRespuesta(EstadoRegistro.CONSULTANDO, "Consultando la disponibilidad…");
            salida.solicitarRegistro(nombre.strip(), JugadorDTO.Avatar.valueOf(avatar));
        } catch (IllegalArgumentException | IllegalStateException e) {
            fallo(e.getMessage());
        }
    }

    public void configurar(ConfiguracionPartida seleccion) {
        if (cerrado || (estado != EstadoRegistro.ANFITRION && estado != EstadoRegistro.CREADA)) return;
        try {
            if (estado == EstadoRegistro.ANFITRION) {
                dominio.crearPartida(seleccion);
                ajustes = seleccion;
            }
            esperarRespuesta(EstadoRegistro.PUBLICANDO, "Partida creada. Esperando confirmación de publicación…");
            salida.publicarPartida(ajustes);
        } catch (IllegalArgumentException | IllegalStateException e) {
            fallo(e.getMessage());
        }
    }

    private void esperarRespuesta(EstadoRegistro pendiente, String mensaje) {
        notificar(pendiente, mensaje);
        espera.restart();
    }

    @Override public void falloEnvioRegistro(int idSolicitud, String motivo) {
        SwingUtilities.invokeLater(() -> {
            if (!cerrado && (estado == EstadoRegistro.CONSULTANDO || estado == EstadoRegistro.PUBLICANDO)
                    && salida.esSolicitudPendiente(idSolicitud)) {
                fallo("Comprueba que el Directorio esté en ejecución y reintenta. " + motivo);
            }
        });
    }

    private void fallo(String motivo) {
        espera.stop();
        EstadoRegistro siguiente = switch (estado) {
            case PUBLICANDO, CREADA -> EstadoRegistro.CREADA;
            case ANFITRION -> EstadoRegistro.ANFITRION;
            default -> EstadoRegistro.ERROR;
        };
        notificar(siguiente, motivo);
    }

    @Override public void update(IConsultaMensaje consulta) {
        var respuesta = consulta.getRespuestaRegistro();
        if (consulta.getRemitente() == 0 && respuesta != null) {
            SwingUtilities.invokeLater(() -> aplicar(respuesta));
        }
    }

    private void aplicar(RespuestaRegistroDTO respuesta) {
        if (cerrado || (estado != EstadoRegistro.CONSULTANDO && estado != EstadoRegistro.PUBLICANDO)) return;
        if (respuesta.estado() == EstadoRegistro.ERROR) {
            fallo(respuesta.aviso());
            return;
        }
        if (estado == EstadoRegistro.PUBLICANDO && respuesta.estado() != EstadoRegistro.PUBLICADA) return;
        if (respuesta.estado() == EstadoRegistro.PUBLICADA && ajustes == null) {
            fallo("Ya hay una partida publicada por este id. Usa su ventana original.");
            return;
        }
        try {
            dominio.confirmarIdRegistro(respuesta.idRegistrado());
            salida.confirmarIdRegistro(respuesta.idRegistrado());
        } catch (RuntimeException e) {
            fallo("No se pudo confirmar la identidad. " + e.getMessage());
            return;
        }
        espera.stop();
        idAnfitrion = respuesta.anfitrion().idPar();
        direccionAnfitrion = respuesta.anfitrion();
        ajustes = respuesta.ajustes();
        notificar(respuesta.estado(), respuesta.aviso());
    }

    public void mostrarAvisoDemo(String aviso) {
        if (!cerrado) notificar(estado, aviso);
    }

    public void cerrar() {
        cerrado = true;
        espera.stop();
        vistas.clear();
    }
}
