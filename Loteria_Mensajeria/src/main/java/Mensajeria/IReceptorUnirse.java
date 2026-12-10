package Mensajeria;

/** Único observador que recibe eventos de red del caso de uso Solicitar unirse a partida. */
public interface IReceptorUnirse {

    void update(IConsultaUnirse consulta);
}
