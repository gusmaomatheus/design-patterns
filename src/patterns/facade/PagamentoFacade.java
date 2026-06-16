package patterns.facade;

public class PagamentoFacade {
    private final ValidadorCartao validadorCartao = new ValidadorCartao();
    private final ProcessadorPagamento processadorPagamento = new ProcessadorPagamento();
    private final NotificadorRecibo notificadorRecibo = new NotificadorRecibo();

    public boolean pagar(String cartao, double valor, String email) {
        if (!validadorCartao.validar(cartao)) {
            System.out.println("[ERRO]: Cartão inválido.");
            return false;
        }

        String transacaoId = processadorPagamento.processar(valor);
        notificadorRecibo.enviar(email, transacaoId);

        return true;
    }
}
