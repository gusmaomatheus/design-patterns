package patterns.facade;

import java.util.UUID;

public class ProcessadorPagamento {
    public String processar(double valor) {
        String id = "TXN-" + System.currentTimeMillis();
        System.out.println("Processando R$ " + valor + " → " + id);
        return id;
    }
}
