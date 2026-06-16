package patterns.state.estados;

import patterns.state.Semaforo;

public interface EstadoSemaforo {
    public void avancar(Semaforo semaforo);
    String getCor();
}
