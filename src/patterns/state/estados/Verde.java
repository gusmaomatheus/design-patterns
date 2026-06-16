package patterns.state.estados;

import patterns.state.Semaforo;

public class Verde implements EstadoSemaforo {
    @Override
    public void avancar(Semaforo s) {
        System.out.println("Passando para Amarelo. Atenção pedestres!");
        s.setEstado(new Amarelo());
    }

    @Override
    public String getCor() {
        return "VERDE";
    }
}
