package patterns.singleton;

public class SandBox {
    public static void main(String[] args) {
        MyLog firstCall = MyLog.getInstance(); // criar a instância (level INFO)
        MyLog secondCall = MyLog.getInstance(); // retorna a mesma

        secondCall.log("Instâncias iguais: " + (firstCall == secondCall), Level.INFO);

        firstCall.log("Sistema iniciado.", Level.INFO); // imprime, pois o nível padrão é igual.

        secondCall.setPriority(Level.WARN); // altera

        secondCall.log("Me ignore.", Level.INFO);

        firstCall.log("Erro: cachorros me mordam!", Level.WARN); // imprime

        secondCall.log("Falha crítica: tchau.", Level.ERROR); // imprime

    }
}
