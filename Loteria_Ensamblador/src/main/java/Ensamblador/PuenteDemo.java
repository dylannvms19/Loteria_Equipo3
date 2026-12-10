package Ensamblador;

import Comunicacion.ComunicacionPartida;
import DTOS.PartidaDTO;
import DTOS.SesionDemoDTO.Asiento;
import Dominio.IDominio;
import MVCRegistrarJugador.ModeloRegistro;
import java.util.List;
import Mensajeria.IConsultaMensaje;
import Mensajeria.IReceptorMensaje;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Prepara Jugar con la lista fijada por el Directorio para esta demo. */
final class PuenteDemo implements IReceptorMensaje {
    private final EnsambladorRed red;
    private final IDominio dominio;
    private final ModeloRegistro registro;
    private final Timer espera;
    private Runnable alAbrir;
    private long intento;
    private List<Asiento> participantesPreparados;
    private boolean abierta;

    PuenteDemo(EnsambladorRed red, IDominio dominio, ModeloRegistro registro) {
        this.red = red;
        this.dominio = dominio;
        this.registro = registro;
        espera = new Timer(6000, e -> fallo("Sin respuesta del Directorio. Vuelve a pulsar Continuar a jugar (demo)."));
        espera.setRepeats(false);
        red.getMensajeria().attach(this);
    }

    void consultar(Runnable alAbrir) {
        if (abierta || this.alAbrir != null) return;
        long actual = ++intento;
        this.alAbrir = alAbrir;
        espera.restart();
        registro.mostrarAvisoDemo("Consultando los participantes de la demo…");
        try {
            red.getMensajeria().consultarSesionDemo(motivo -> SwingUtilities.invokeLater(() -> {
                if (this.alAbrir != null && intento == actual) fallo(motivo);
            }));
        } catch (RuntimeException e) {
            fallo("No se pudo consultar el Directorio. " + e.getMessage());
        }
    }

    @Override public void update(IConsultaMensaje consulta) {
        var sesion = consulta.getSesionDemo();
        if (consulta.getRemitente() != 0 || sesion == null) return;
        SwingUtilities.invokeLater(() -> {
            if (alAbrir == null) return;
            espera.stop();
            Runnable continuar = alAbrir;
            alAbrir = null;
            if (sesion.participantes().isEmpty()) {
                registro.mostrarAvisoDemo(sesion.aviso());
                return;
            }
            try {
                abrir(sesion.participantes());
            } catch (RuntimeException e) {
                fallo("No se pudo abrir Jugar. " + e.getMessage());
                return;
            }
            abierta = true;
            continuar.run();
        });
    }

    private void fallo(String motivo) {
        alAbrir = null;
        espera.stop();
        registro.mostrarAvisoDemo(motivo);
    }

    void cerrar() {
        alAbrir = null;
        espera.stop();
        red.getMensajeria().detach(this);
    }

    private void abrir(List<Asiento> asientos) {
        int host = registro.getIdAnfitrion();
        if (participantesPreparados == null) {
            dominio.prepararDemo(asientos.stream()
                    .map(a -> new IDominio.Participante(a.direccion().idPar(), a.nombre(), a.avatar())).toList(), host, registro.getAjustes());
            participantesPreparados = asientos;
        } else if (!participantesPreparados.equals(asientos)) {
            throw new IllegalStateException("El Directorio devolvió otros participantes para la partida preparada.");
        }
        red.getDirectorio().reemplazar(asientos.stream().map(Asiento::direccion).toList());
        var enlace = new ComunicacionPartida(red.getMensajeria()) {
            @Override public void publicar(PartidaDTO estado) {
                for (var jugador : estado.getJugadores()) {
                    if (!jugador.isActivo() && jugador.getId() != red.getIdLocal()) {
                        red.getDirectorio().quitar(jugador.getId());
                    }
                }
                super.publicar(estado);
            }
        };
        new EnsambladorPartida(red).abrir(dominio, host, enlace);
    }
}
