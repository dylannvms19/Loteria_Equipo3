package Comunicacion;

import DTOS.PartidaDTO;
import Griton.IGriton;
import MVC_JugarPartida.ModeloPartida;
import Mensajeria.IConsultaMensaje;
import Mensajeria.IMensajeria;
import Mensajeria.IReceptorMensaje;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Conecta al modelo con Mensajería y delega el ritmo de las cartas al Gritón. */
public class ComunicacionPartida implements IReceptorMensaje {

    private final IMensajeria mensajeria;
    private ModeloPartida modelo;
    private IGriton griton;
    private final java.util.Set<Integer> listos = new java.util.HashSet<>();
    private Timer espera;
    private boolean cerrada;
    private int idAnfitrion = 1;

    public ComunicacionPartida(IMensajeria mensajeria) {
        this.mensajeria = mensajeria;
    }

    public ComunicacionPartida() {
        this(null);
    }

    public void conectarModelo(ModeloPartida modelo) {
        this.modelo = modelo;
    }

    public void conectarGriton(IGriton griton) {
        this.griton = griton;
    }

    /** Suscribe el enlace tras conectar el modelo y abrir el transporte del par. */
    public boolean tieneGriton() { return griton != null; }

    public void preparar(int idLocal) {
        preparar(idLocal, 1);
    }

    public void preparar(int idLocal, int idAnfitrion) {
        this.idAnfitrion = idAnfitrion;
        mensajeria.attach(this);
        if (!tieneGriton()) {
            // La foto inicial sin carta avisa que el invitado abrió la demo.
            espera = new Timer(1000, evento -> modelo.publicarEstado());
            espera.start();
            modelo.publicarEstado();
        }
    }

    public void publicar(PartidaDTO partida) {
        if (mensajeria != null) {
            mensajeria.enviar(partida);
        }
    }

    @Override
    public void update(IConsultaMensaje consulta) {
        if (consulta == null) {
            return;
        }
        // Capturamos los datos antes de pasar a Swing. Mensajería puede recibir otro sobre.
        PartidaDTO foto = consulta.getPartida();
        int remitente = consulta.getRemitente();
        if (foto != null) {
            SwingUtilities.invokeLater(() -> recibir(foto, remitente));
        }
    }

    private void recibir(PartidaDTO foto, int remitente) {
        if (cerrada) {
            return;
        }
        if (foto.getCartaActual() == null && !foto.isFinalizada()) {
            if (tieneGriton()) {
                var otros = modelo.getJugadores();
                if (otros.stream().noneMatch(j -> j.getId() == remitente)) return;
                listos.add(remitente);
                modelo.recibirPreparacion(foto);
                if (!modelo.isIniciada()) {
                    if (listos.size() == otros.size()) modelo.iniciarGriton();
                } else {
                    // Contesta al aviso de disponibilidad con el estado local del anfitrión.
                    modelo.publicarEstado();
                }
            }
            return;
        }
        if (!modelo.isIniciada() && remitente != idAnfitrion) {
            return;
        }
        modelo.actualizar(foto);
        if (espera != null) {
            espera.stop();
        }
    }

    public void iniciarGriton() {
        if (griton != null) {
            griton.iniciar();
        }
    }

    public void siguiente() {
        if (griton != null) {
            griton.siguiente();
        }
    }

    public void detenerSiFinalizo() {
        if (modelo.isFinalizada() || !modelo.hayCartas()) {
            detener();
        }
    }

    public void detener() {
        if (griton != null) {
            griton.detener();
        }
    }

    public void cambiarAutomatico() {
        if (griton != null) {
            if (griton.isAutomatico()) {
                griton.detener();
            } else {
                griton.iniciar();
            }
            modelo.notificar();
        }
    }

    public void cambiarIntervalo(int milisegundos) {
        if (griton != null) {
            griton.cambiarIntervalo(milisegundos);
            modelo.notificar();
        }
    }

    public boolean isAutomatico() {
        return griton != null && griton.isAutomatico();
    }

    public int getIntervalo() {
        return griton == null ? 3000 : griton.getIntervalo();
    }

    public void cerrar() {
        cerrada = true;
        detener();
        if (espera != null) {
            espera.stop();
        }
        if (mensajeria != null) {
            mensajeria.detach(this);
        }
    }
}
