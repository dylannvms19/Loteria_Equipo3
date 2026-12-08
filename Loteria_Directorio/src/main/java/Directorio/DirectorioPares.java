
package Directorio;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Directorio de pares: quién está en la red y dónde escucha. Lo usan los dos lados del diagrama:
 * el Par (guarda lo que le responde el servidor) y el Servidor central (guarda los registros).
 * Es seguro entre hilos.
 *
 * @author Dylan
 */
public class DirectorioPares implements IDirectorioPares {
    private final Map<Integer, DireccionPar> pares = new HashMap<Integer, DireccionPar>();
    private DireccionPar servidor;

    @Override
    public synchronized DireccionPar buscar(int idPar) {
        return pares.get(idPar);
    }

    @Override
    public synchronized List<DireccionPar> listarOtros(int idLocal) {
        List<DireccionPar> otros = new ArrayList<DireccionPar>();
        for (DireccionPar par : pares.values()) {
            if (par.idPar() != idLocal
                    && (servidor == null || par.idPar() != servidor.idPar())) {
                otros.add(par);
            }
        }
        return otros;
    }

    @Override
    public synchronized DireccionPar getServidor() { return servidor; }

    @Override
    public synchronized void setServidor(DireccionPar servidor) { this.servidor = servidor; }

    /** @return true si el id era nuevo (si ya existía, se actualiza su dirección). */
    public synchronized boolean agregar(DireccionPar par) {
        return pares.put(par.idPar(), par) == null;
    }

    public synchronized void quitar(int idPeer) {
        pares.remove(idPeer);
    }

    /** Sustituye todo el contenido por la lista dada. */
    public synchronized void reemplazar(Collection<DireccionPar> nuevos) {
        pares.clear();
        for (DireccionPar p : nuevos) {
            pares.put(p.idPar(), p);
        }
    }

    /** Copia ordenada por id. */
    public synchronized List<DireccionPar> obtener() {
        List<DireccionPar> copia = new ArrayList<>(pares.values());
        copia.sort(java.util.Comparator.comparingInt(DireccionPar::idPar));
        return copia;
    }

    public synchronized int tamano() {
        return pares.size();
    }

    /** Formato de cable de la lista: {@code 1@host:6001;2@host:6002} (vacío si no hay pares). */
    public String serializar() {
        StringBuilder sb = new StringBuilder();
        for (DireccionPar p : obtener()) {
            if (sb.length() > 0) {
                sb.append(';');
            }
            sb.append(p.idPar()).append('@').append(p.ip()).append(':').append(p.puerto());
        }
        return sb.toString();
    }

    /** Inversa de {@link #serializar()}. Lanza IllegalArgumentException si algún elemento es inválido. */
    public static List<DireccionPar> parsearLista(String texto) {
        List<DireccionPar> lista = new ArrayList<DireccionPar>();
        if (texto == null || texto.isBlank()) {
            return lista;
        }
        for (String elemento : texto.split(";")) {
            lista.add(DireccionPar.parsear(elemento));
        }
        return lista;
    }
}
