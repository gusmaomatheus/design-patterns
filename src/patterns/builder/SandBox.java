package patterns.builder;

public class SandBox {
    public static void main(String[] args) {
        HttpRequest get = new HttpRequest.Builder("https://api.exemplo.com/usuarios")
                .header("Authorization", "Bearer token123")
                .timeout(10)
                .build();

        HttpRequest post = new HttpRequest.Builder("https://api.exemplo.com/produtos")
                .method("POST")
                .header("Content-Type", "application/json")
                .body("{\"nome\": \"Notebook\"}")
                .build();

        System.out.println(get);
        System.out.println(post);
    }
}
