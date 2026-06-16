package patterns.facade;

public class ValidadorCartao {
    public boolean validar(String numero) {
        System.out.println("Validando cartão " + numero + "...");
        return numero != null && numero.length() == 16;
    }
}
