package patterns.facade;

public class SandBox {
    public static void main(String[] args) {
        PagamentoFacade facade = new PagamentoFacade();
        facade.pagar("1234567890123456", 199.90, "ana@email.com");
    }
}
