package patterns.facade;

public class NotificadorRecibo {
    public void enviar(String email, String transacaoId) {
        System.out.println("Recibo " + transacaoId + " enviado para " + email);
    }
}
