package patterns.state.estados;

import patterns.state.Semaforo;

public class Vermelho implements EstadoSemaforo {
    @Override
    public void avancar(Semaforo s) {
        System.out.println("Passando para Verde. Veículos podem avançar!");
        s.setEstado(new Verde());
    }

    @Override
    public String getCor() {
        return "VERMELHO";
    }
}