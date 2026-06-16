package patterns.state;

import patterns.state.estados.EstadoSemaforo;
import patterns.state.estados.Verde;

public class Semaforo {
    private EstadoSemaforo estado;

    public Semaforo() {
        this.estado = new Verde();
    }

    public void avancar() {
        System.out.print("Estado atual: " + estado.getCor() + " → ");
        estado.avancar(this);
    }

    public String getEstado() {
        return estado.getCor();
    }

    public void setEstado(EstadoSemaforo e) {
        this.estado = e;
    }
}
