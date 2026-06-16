package patterns.state.estados;

import patterns.state.Semaforo;

public class Amarelo implements EstadoSemaforo {
    @Override
    public void avancar(Semaforo s) {
        System.out.println("Passando para Vermelho. Pedestres podem atravessar!");
        s.setEstado(new Vermelho());
    }

    @Override
    public String getCor() {
        return "AMARELO";
    }
}