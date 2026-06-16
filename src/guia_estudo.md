# 📚 Guia de Estudo — Padrões de Projeto (Design Patterns)
> Baseado nos slides APOO – IFSP São Carlos e em Refactoring Guru  
> Padrões: **Singleton · Facade · Factory Method · State · Builder · Observer · Decorator**

---

## 📋 Visão Geral

| Padrão | Categoria | Intenção central |
|---|---|---|
| Singleton | Criacional | Garantir uma única instância globalmente acessível |
| Factory Method | Criacional | Delegar a criação de objetos a subclasses |
| Builder | Criacional | Construir objetos complexos passo a passo |
| Facade | Estrutural | Interface simplificada para um subsistema complexo |
| Decorator | Estrutural | Adicionar comportamentos a objetos em tempo de execução |
| State | Comportamental | Mudar o comportamento de um objeto quando seu estado muda |
| Observer | Comportamental | Notificar múltiplos objetos sobre eventos de um publicador |

---

## 1. Singleton

### Conceito
Garante que uma classe tenha **uma única instância** e fornece um ponto de acesso global a ela. O construtor é tornado privado; a instância é criada e retornada por um método estático.

**Quando usar:** logging, pool de conexões, cache, gestão de configuração — qualquer recurso compartilhado onde duas instâncias causariam inconsistência.

**Prós:** instância única garantida · inicialização tardia (lazy) · acesso global centralizado  
**Contras:** dificulta testes (estado compartilhado) · alto acoplamento se usado em excesso · problemas de concorrência se mal implementado

### Exemplo comentado (thread-safe com Double-Checked Locking)

```java
public class AppLogger {

    // volatile garante que a variável seja lida da memória principal,
    // não de cache local de thread — essencial para o DCL funcionar.
    private volatile static AppLogger instance;

    private AppLogger() {
        // construtor privado: ninguém de fora pode chamar "new AppLogger()"
        System.out.println("Logger inicializado.");
    }

    public static AppLogger getInstance() {
        // Primeiro check: se já existe instância, retorna sem entrar no bloco sincronizado.
        // Isso evita o custo do synchronized em toda chamada após a criação.
        if (instance == null) {
            // synchronized garante que só uma thread por vez execute este bloco.
            synchronized (AppLogger.class) {
                // Segundo check: outra thread pode ter criado a instância
                // enquanto esta estava esperando pelo lock.
                if (instance == null) {
                    instance = new AppLogger();
                }
            }
        }
        return instance;
    }

    public void log(String message) {
        System.out.println("[LOG] " + message);
    }
}
```

```java
// Uso:
public class Main {
    public static void main(String[] args) {
        AppLogger a = AppLogger.getInstance(); // cria a instância
        AppLogger b = AppLogger.getInstance(); // retorna a mesma

        a.log("Aplicação iniciada.");
        System.out.println(a == b); // true — são o mesmo objeto
    }
}
```

---

## 2. Factory Method

### Conceito
Define uma **interface para criar objetos**, mas deixa as **subclasses decidirem** qual classe concreta instanciar. Separa a lógica de criação da lógica de uso.

**Quando usar:** quando o tipo exato do objeto a criar não é conhecido até o tempo de execução · quando você quer que subclasses controlem a criação · quando a criação envolve lógica complexa que não deve ficar na classe cliente.

**Prós:** desacopla criação de uso · fácil de adicionar novos tipos sem alterar código existente (Princípio Aberto-Fechado)  
**Contras:** pode aumentar a quantidade de classes no projeto

### Exemplo comentado

```java
// ── Produto (abstração) ──────────────────────────────────────────────────
public interface Notificacao {
    void enviar(String mensagem);
}

// ── Produtos Concretos ───────────────────────────────────────────────────
public class NotificacaoEmail implements Notificacao {
    @Override
    public void enviar(String mensagem) {
        System.out.println("[EMAIL] " + mensagem);
    }
}

public class NotificacaoSMS implements Notificacao {
    @Override
    public void enviar(String mensagem) {
        System.out.println("[SMS] " + mensagem);
    }
}

// ── Criador abstrato (contém o Factory Method) ───────────────────────────
public abstract class NotificacaoService {

    // Este é o Factory Method: abstrato, retorna a abstração do produto.
    // Cada subclasse decide qual produto concreto criar.
    protected abstract Notificacao criarNotificacao();

    // Método de negócio que usa o factory method internamente.
    // O criador não sabe qual produto concreto será usado.
    public void notificar(String mensagem) {
        Notificacao n = criarNotificacao(); // chama o factory method
        n.enviar(mensagem);
    }
}

// ── Criadores Concretos ───────────────────────────────────────────────────
public class EmailNotificacaoService extends NotificacaoService {
    @Override
    protected Notificacao criarNotificacao() {
        return new NotificacaoEmail(); // decide o produto concreto
    }
}

public class SMSNotificacaoService extends NotificacaoService {
    @Override
    protected Notificacao criarNotificacao() {
        return new NotificacaoSMS();
    }
}
```

```java
// Uso:
public class Main {
    public static void main(String[] args) {
        // O cliente trabalha com a abstração — não sabe qual produto é criado.
        NotificacaoService service = new EmailNotificacaoService();
        service.notificar("Seu pedido foi aprovado!");

        service = new SMSNotificacaoService();
        service.notificar("Código de verificação: 4892");
    }
}
```

---

## 3. Builder

### Conceito
Constrói **objetos complexos passo a passo**, permitindo criar diferentes representações do mesmo objeto usando o mesmo processo de construção. Resolve o problema do "construtor telescópico" (construtores com muitos parâmetros opcionais).

**Quando usar:** objetos com muitos campos opcionais · quando a ordem de inicialização importa · quando você precisa de diferentes representações do mesmo objeto.

**Prós:** construção passo a passo · reutilização do código de construção · separação clara entre construção e representação  
**Contras:** aumenta a quantidade de classes; pode ser overkill para objetos simples

### Exemplo comentado

```java
// ── Produto ───────────────────────────────────────────────────────────────
// Objeto complexo que não deve ser construído diretamente com new.
public class Pizza {
    private String tamanho;
    private String massa;
    private boolean queijo;
    private boolean pepperoni;
    private boolean cogumelos;

    // Construtor privado: só o Builder pode criar uma Pizza.
    private Pizza(Builder builder) {
        this.tamanho   = builder.tamanho;
        this.massa     = builder.massa;
        this.queijo    = builder.queijo;
        this.pepperoni = builder.pepperoni;
        this.cogumelos = builder.cogumelos;
    }

    @Override
    public String toString() {
        return "Pizza [" + tamanho + ", massa=" + massa
               + (queijo    ? ", queijo"    : "")
               + (pepperoni ? ", pepperoni" : "")
               + (cogumelos ? ", cogumelos" : "")
               + "]";
    }

    // ── Builder interno (static) ──────────────────────────────────────────
    public static class Builder {
        // Campo obrigatório
        private final String tamanho;
        // Campos opcionais com valores padrão
        private String  massa     = "fina";
        private boolean queijo    = false;
        private boolean pepperoni = false;
        private boolean cogumelos = false;

        public Builder(String tamanho) {
            // O tamanho é obrigatório, recebido no construtor do Builder.
            this.tamanho = tamanho;
        }

        // Cada método retorna "this" para permitir encadeamento (fluent interface).
        public Builder massa(String massa) {
            this.massa = massa;
            return this;
        }

        public Builder comQueijo() {
            this.queijo = true;
            return this;
        }

        public Builder comPepperoni() {
            this.pepperoni = true;
            return this;
        }

        public Builder comCogumelos() {
            this.cogumelos = true;
            return this;
        }

        // build() termina a construção e retorna o produto.
        public Pizza build() {
            return new Pizza(this);
        }
    }
}
```

```java
// Uso:
public class Main {
    public static void main(String[] args) {
        // Interface fluente: parece uma "receita" de construção.
        Pizza p1 = new Pizza.Builder("Grande")
                .massa("grossa")
                .comQueijo()
                .comPepperoni()
                .build();

        Pizza p2 = new Pizza.Builder("Pequena")
                .comCogumelos()
                .build();

        System.out.println(p1); // Pizza [Grande, massa=grossa, queijo, pepperoni]
        System.out.println(p2); // Pizza [Pequena, massa=fina, cogumelos]
    }
}
```

---

## 4. Facade

### Conceito
Fornece uma **interface simplificada** para um conjunto de classes de um subsistema complexo. Reduz o acoplamento entre clientes e o subsistema — o cliente interage apenas com a fachada.

**Quando usar:** ao integrar bibliotecas/APIs externas complexas · quando um subsistema tem muitas classes interdependentes · para criar uma "camada de anticorrupção" (DDD).

**Prós:** simplifica uso do subsistema · reduz acoplamento · isola o cliente de mudanças internas  
**Contras:** pode virar um "God Object" se crescer demais · pode limitar acesso a funcionalidades avançadas

### Exemplo comentado

```java
// ── Subsistema de Home Theater (complexo por si só) ─────────────────────
class Projetor {
    public void ligar()  { System.out.println("Projetor ligado."); }
    public void desligar() { System.out.println("Projetor desligado."); }
    public void setEntrada(String entrada) { System.out.println("Projetor: entrada = " + entrada); }
}

class SomSurrond {
    public void ligar()  { System.out.println("Som Surrond ligado."); }
    public void desligar() { System.out.println("Som Surrond desligado."); }
    public void setVolume(int v) { System.out.println("Volume: " + v); }
}

class StreamingPlayer {
    public void ligar()  { System.out.println("Player ligado."); }
    public void desligar() { System.out.println("Player desligado."); }
    public void play(String filme) { System.out.println("Reproduzindo: " + filme); }
}

class Luzes {
    public void escurecer(int nivel) { System.out.println("Luzes em " + nivel + "%."); }
    public void acender() { System.out.println("Luzes acesas."); }
}

// ── Facade ────────────────────────────────────────────────────────────────
// O cliente só precisa conhecer esta classe — não precisa saber que
// existem Projetor, SomSurrond, StreamingPlayer e Luzes.
public class HomeTheaterFacade {

    private final Projetor projetor;
    private final SomSurrond som;
    private final StreamingPlayer player;
    private final Luzes luzes;

    public HomeTheaterFacade() {
        // A Facade cria e orquestra os componentes do subsistema.
        this.projetor = new Projetor();
        this.som      = new SomSurrond();
        this.player   = new StreamingPlayer();
        this.luzes    = new Luzes();
    }

    // Interface simples para o cliente:
    public void assistirFilme(String filme) {
        System.out.println("--- Preparando o cinema em casa ---");
        luzes.escurecer(10);
        projetor.ligar();
        projetor.setEntrada("HDMI");
        som.ligar();
        som.setVolume(20);
        player.ligar();
        player.play(filme);
    }

    public void encerrarFilme() {
        System.out.println("--- Encerrando sessão ---");
        player.desligar();
        som.desligar();
        projetor.desligar();
        luzes.acender();
    }
}
```

```java
// Uso:
public class Main {
    public static void main(String[] args) {
        HomeTheaterFacade cinema = new HomeTheaterFacade();
        cinema.assistirFilme("Interestelar");
        // ... filme ...
        cinema.encerrarFilme();
    }
}
```

---

## 5. Decorator

### Conceito
Permite **adicionar comportamentos a objetos** de forma dinâmica, em tempo de execução, ao "embrulhá-los" em objetos decoradores. Alternativa flexível à herança para extensão de funcionalidades.

**Quando usar:** quando você precisa adicionar responsabilidades a objetos sem alterar a classe · quando herança seria impraticável (explosão de subclasses) · para combinar comportamentos livremente.

**Prós:** alternativa flexível à herança · combina comportamentos em tempo de execução · respeita o Princípio da Responsabilidade Única  
**Contras:** muitos decoradores pequenos podem dificultar a leitura · a ordem de aplicação dos decoradores importa

### Exemplo comentado

```java
// ── Componente (interface base) ───────────────────────────────────────────
public interface Cafe {
    String getDescricao();
    double getPreco();
}

// ── Componente Concreto ───────────────────────────────────────────────────
public class CafeSimples implements Cafe {
    @Override
    public String getDescricao() { return "Café simples"; }

    @Override
    public double getPreco() { return 2.00; }
}

// ── Decorador Base ────────────────────────────────────────────────────────
// Implementa a mesma interface do componente E mantém uma referência a ele.
// Isso é o que permite o "empilhamento" de decoradores.
public abstract class CafeDecorador implements Cafe {
    protected final Cafe cafe; // referência ao componente (ou a outro decorador)

    public CafeDecorador(Cafe cafe) {
        this.cafe = cafe;
    }

    @Override
    public String getDescricao() { return cafe.getDescricao(); }

    @Override
    public double getPreco() { return cafe.getPreco(); }
}

// ── Decoradores Concretos ─────────────────────────────────────────────────
public class ComLeite extends CafeDecorador {
    public ComLeite(Cafe cafe) { super(cafe); }

    @Override
    public String getDescricao() {
        // Delega para o componente interno e adiciona a própria descrição.
        return cafe.getDescricao() + ", leite";
    }

    @Override
    public double getPreco() {
        return cafe.getPreco() + 0.50; // acrescenta o custo do leite
    }
}

public class ComChocolate extends CafeDecorador {
    public ComChocolate(Cafe cafe) { super(cafe); }

    @Override
    public String getDescricao() { return cafe.getDescricao() + ", chocolate"; }

    @Override
    public double getPreco() { return cafe.getPreco() + 0.75; }
}

public class ComCanela extends CafeDecorador {
    public ComCanela(Cafe cafe) { super(cafe); }

    @Override
    public String getDescricao() { return cafe.getDescricao() + ", canela"; }

    @Override
    public double getPreco() { return cafe.getPreco() + 0.25; }
}
```

```java
// Uso:
public class Main {
    public static void main(String[] args) {
        // Começa com um café simples e vai "embrulhando" com decoradores.
        Cafe meuCafe = new CafeSimples();
        meuCafe = new ComLeite(meuCafe);
        meuCafe = new ComChocolate(meuCafe);
        meuCafe = new ComCanela(meuCafe);

        System.out.println(meuCafe.getDescricao());
        // Café simples, leite, chocolate, canela
        System.out.printf("R$ %.2f%n", meuCafe.getPreco());
        // R$ 3.50
    }
}
```

---

## 6. State

### Conceito
Permite que um objeto **altere seu comportamento quando seu estado interno muda**, parecendo mudar de classe. Elimina grandes cadeias de `if/switch` para tratamento de estados.

**Quando usar:** quando um objeto tem comportamento diferente dependendo do seu estado atual · quando há muitas condicionais baseadas em estado espalhadas pelo código · para modelar máquinas de estado finito.

**Prós:** elimina condicionais de estado · facilita adição de novos estados (Aberto-Fechado) · código organizado por responsabilidade  
**Contras:** pode criar muitas classes pequenas · overkill para poucos estados simples

### Exemplo comentado

```java
// ── Interface State ───────────────────────────────────────────────────────
public interface EstadoPedido {
    void confirmar(Pedido pedido);
    void enviar(Pedido pedido);
    void entregar(Pedido pedido);
    void cancelar(Pedido pedido);
}

// ── Contexto ──────────────────────────────────────────────────────────────
// O Pedido é o "contexto" — delega as operações ao estado atual.
public class Pedido {
    private EstadoPedido estadoAtual;
    private final String id;

    public Pedido(String id) {
        this.id = id;
        // Estado inicial ao criar o pedido.
        this.estadoAtual = new EstadoPendente();
    }

    // Método que permite ao estado trocar o estado do contexto.
    public void setEstado(EstadoPedido novoEstado) {
        this.estadoAtual = novoEstado;
    }

    // Operações delegadas ao estado atual — não há if/switch aqui.
    public void confirmar() { estadoAtual.confirmar(this); }
    public void enviar()    { estadoAtual.enviar(this); }
    public void entregar()  { estadoAtual.entregar(this); }
    public void cancelar()  { estadoAtual.cancelar(this); }

    public String getId() { return id; }
}

// ── Estados Concretos ─────────────────────────────────────────────────────
public class EstadoPendente implements EstadoPedido {
    @Override
    public void confirmar(Pedido p) {
        System.out.println("Pedido " + p.getId() + " confirmado!");
        p.setEstado(new EstadoConfirmado()); // transição de estado
    }
    @Override
    public void enviar(Pedido p)    { System.out.println("Erro: confirme o pedido primeiro."); }
    @Override
    public void entregar(Pedido p)  { System.out.println("Erro: pedido ainda não confirmado."); }
    @Override
    public void cancelar(Pedido p) {
        System.out.println("Pedido " + p.getId() + " cancelado.");
        p.setEstado(new EstadoCancelado());
    }
}

public class EstadoConfirmado implements EstadoPedido {
    @Override
    public void confirmar(Pedido p)  { System.out.println("Pedido já confirmado."); }
    @Override
    public void enviar(Pedido p) {
        System.out.println("Pedido " + p.getId() + " enviado!");
        p.setEstado(new EstadoEnviado());
    }
    @Override
    public void entregar(Pedido p)   { System.out.println("Erro: pedido ainda não foi enviado."); }
    @Override
    public void cancelar(Pedido p) {
        System.out.println("Pedido " + p.getId() + " cancelado após confirmação.");
        p.setEstado(new EstadoCancelado());
    }
}

public class EstadoEnviado implements EstadoPedido {
    @Override
    public void confirmar(Pedido p)  { System.out.println("Pedido já confirmado e enviado."); }
    @Override
    public void enviar(Pedido p)     { System.out.println("Pedido já enviado."); }
    @Override
    public void entregar(Pedido p) {
        System.out.println("Pedido " + p.getId() + " entregue!");
        p.setEstado(new EstadoEntregue());
    }
    @Override
    public void cancelar(Pedido p)   { System.out.println("Erro: não é possível cancelar pedido em trânsito."); }
}

public class EstadoEntregue implements EstadoPedido {
    @Override
    public void confirmar(Pedido p)  { System.out.println("Pedido já entregue."); }
    @Override
    public void enviar(Pedido p)     { System.out.println("Pedido já entregue."); }
    @Override
    public void entregar(Pedido p)   { System.out.println("Pedido já entregue."); }
    @Override
    public void cancelar(Pedido p)   { System.out.println("Erro: não é possível cancelar pedido entregue."); }
}

public class EstadoCancelado implements EstadoPedido {
    private void erro() { System.out.println("Pedido cancelado. Nenhuma operação permitida."); }
    @Override public void confirmar(Pedido p) { erro(); }
    @Override public void enviar(Pedido p)    { erro(); }
    @Override public void entregar(Pedido p)  { erro(); }
    @Override public void cancelar(Pedido p)  { erro(); }
}
```

```java
// Uso:
public class Main {
    public static void main(String[] args) {
        Pedido pedido = new Pedido("PED-001");
        pedido.enviar();     // Erro: confirme primeiro
        pedido.confirmar();  // Pedido confirmado!
        pedido.enviar();     // Pedido enviado!
        pedido.cancelar();   // Erro: em trânsito
        pedido.entregar();   // Pedido entregue!
        pedido.cancelar();   // Erro: já entregue
    }
}
```

---

## 7. Observer

### Conceito
Define um mecanismo de **assinatura/publicação** onde múltiplos objetos (assinantes/observers) são automaticamente notificados quando um objeto observado (publicador/subject) muda de estado.

**Quando usar:** quando mudanças em um objeto exigem atualizar outros · quando o número de objetos interessados não é conhecido previamente · para implementar sistemas de eventos desacoplados.

**Prós:** desacoplamento entre publicador e assinantes · assinantes podem ser adicionados/removidos em tempo de execução · respeita o Princípio Aberto-Fechado  
**Contras:** assinantes podem ser notificados em ordem inesperada · referências circulares podem ocorrer se o assinante modifica o publicador

### Exemplo comentado

```java
import java.util.ArrayList;
import java.util.List;

// ── Interface Observer (Assinante) ────────────────────────────────────────
public interface Observer {
    // Método chamado pelo publicador quando algo acontece.
    void atualizar(String evento, Object dados);
}

// ── Interface Subject (Publicador) ────────────────────────────────────────
public interface Subject {
    void inscrever(Observer observer);
    void desinscrever(Observer observer);
    void notificarObservers(String evento, Object dados);
}

// ── Publicador Concreto ───────────────────────────────────────────────────
public class Estoque implements Subject {
    private final List<Observer> observers = new ArrayList<>();
    private final String produto;
    private int quantidade;

    public Estoque(String produto, int quantidade) {
        this.produto   = produto;
        this.quantidade = quantidade;
    }

    @Override
    public void inscrever(Observer o)    { observers.add(o); }

    @Override
    public void desinscrever(Observer o) { observers.remove(o); }

    @Override
    public void notificarObservers(String evento, Object dados) {
        // Percorre todos os inscritos e notifica cada um.
        for (Observer o : observers) {
            o.atualizar(evento, dados);
        }
    }

    // Método de negócio: quando o estoque muda, notifica automaticamente.
    public void adicionarEstoque(int qtd) {
        this.quantidade += qtd;
        notificarObservers("REABASTECIMENTO", produto + " — nova qtd: " + quantidade);
    }

    public void removerEstoque(int qtd) {
        this.quantidade -= qtd;
        if (this.quantidade < 5) {
            notificarObservers("ESTOQUE_BAIXO", produto + " — apenas " + quantidade + " unidades!");
        }
    }
}

// ── Assinantes Concretos ─────────────────────────────────────────────────
public class ClienteInteressado implements Observer {
    private final String nome;

    public ClienteInteressado(String nome) { this.nome = nome; }

    @Override
    public void atualizar(String evento, Object dados) {
        if ("REABASTECIMENTO".equals(evento)) {
            System.out.println("[CLIENTE " + nome + "] Produto reabastecido: " + dados);
        }
    }
}

public class GestorDeEstoque implements Observer {
    @Override
    public void atualizar(String evento, Object dados) {
        if ("ESTOQUE_BAIXO".equals(evento)) {
            System.out.println("[GESTOR] ⚠️  Alerta de estoque baixo: " + dados);
        }
    }
}
```

```java
// Uso:
public class Main {
    public static void main(String[] args) {
        Estoque estoque = new Estoque("Notebook", 10);

        // Assinantes se inscrevem no publicador.
        estoque.inscrever(new ClienteInteressado("Ana"));
        estoque.inscrever(new ClienteInteressado("Bruno"));
        estoque.inscrever(new GestorDeEstoque());

        estoque.removerEstoque(7); // cai para 3 → dispara ESTOQUE_BAIXO
        // [GESTOR] ⚠️ Alerta de estoque baixo: Notebook — apenas 3 unidades!

        estoque.adicionarEstoque(20); // → dispara REABASTECIMENTO
        // [CLIENTE Ana] Produto reabastecido: ...
        // [CLIENTE Bruno] Produto reabastecido: ...
    }
}
```

---

## 🧩 Exercícios Práticos

### Exercício 1 — Singleton: Logger Configurável
Implemente uma classe `MyLog` que:
- Seja Singleton thread-safe.
- Suporte três níveis de prioridade: `INFORMATION`, `WARNING`, `ERROR`.
- Tenha um método `setPriority(Level level)` para configurar o nível mínimo.
- Tenha um método `log(String message, Level level)` que só imprime se `level >= prioridade configurada`.
- Exemplo: configurado como `WARNING`, mensagens `INFORMATION` são ignoradas; `WARNING` e `ERROR` são impressas.

---

### Exercício 2 — Factory Method: Exportador de Dados
Crie um sistema de exportação que suporte os formatos **JSON** e **XML**:
- Interface `Exportador` com método `exportar(List<String> dados): String`.
- Implementações `ExportadorJSON` e `ExportadorXML`.
- Classe abstrata `ExportadorService` com factory method `criarExportador()` e método `processar(List<String> dados)`.
- Concretas `JSONExportadorService` e `XMLExportadorService`.
- Demonstre que adicionar um novo formato (ex: CSV) não exige alterar as classes existentes.

---

### Exercício 3 — Builder: Construtor de Requisições HTTP
Crie uma classe `HttpRequest` imutável com:
- Campos: `url` (obrigatório), `method` (padrão GET), `headers` (Map), `body` (opcional), `timeout` (padrão 30s).
- Use o padrão Builder com interface fluente.
- O método `build()` deve lançar `IllegalStateException` se `url` for nula ou vazia.
- Demonstre a criação de pelo menos três requisições distintas.

---

### Exercício 4 — Facade: Sistema de Pagamento
Crie uma fachada `PagamentoFacade` que simplifique a interação com três subsistemas:
- `ValidadorCartao` com método `validar(String numero): boolean`.
- `ProcessadorPagamento` com método `processar(double valor): String` (retorna ID da transação).
- `EnviadorRecibo` com método `enviar(String email, String transacaoId): void`.
- A fachada deve expor apenas `pagar(String cartao, double valor, String email): boolean`.

---

### Exercício 5 — Decorator: Sistema de Texto
Crie um sistema de formatação de texto:
- Interface `TextoFormatado` com método `getTexto(): String`.
- Implementação concreta `TextoSimples`.
- Decoradores: `NegritoDecorador`, `ItalicoDecorador`, `SublinhadoDecorador`, `MaiusculoDecorador`.
- Permita empilhar decoradores em qualquer ordem.
- Exemplo: `new MaiusculoDecorador(new NegritoDecorador(new TextoSimples("olá")))` → `**OLÁ**`.

---

### Exercício 6 — State: Semáforo
Modele um semáforo com o padrão State:
- Estados: `Vermelho`, `Amarelo`, `Verde`.
- Contexto `Semaforo` com método `avancar()` que transita entre estados.
- Sequência: Verde → Amarelo → Vermelho → Verde → ...
- Cada estado deve imprimir o comportamento esperado de um pedestre ao chamar `avancar()`.

---

### Exercício 7 — Observer: Sistema de Clima
Implemente um sistema meteorológico:
- Publicador `EstacaoMeteorologica` com dados de temperatura, umidade e pressão.
- Assinantes: `DisplayAtual` (mostra os dados atuais), `AlertaChuva` (avisa quando umidade > 80%), `EstatisticasTempo` (calcula médias de temperatura).
- Quando a estação atualizar medições, todos os assinantes devem ser notificados.

---

## ✅ Gabarito Explicado

### Gabarito 1 — Singleton: Logger Configurável

```java
public class MyLog {

    // Enum define os níveis em ordem crescente de prioridade.
    public enum Level {
        INFORMATION(0), WARNING(1), ERROR(2);

        private final int prioridade;
        Level(int p) { this.prioridade = p; }
        public int getPrioridade() { return prioridade; }
    }

    private volatile static MyLog instance;
    private Level nivelMinimo = Level.INFORMATION; // padrão: tudo é logado

    private MyLog() {}

    public static MyLog getInstance() {
        if (instance == null) {
            synchronized (MyLog.class) {
                if (instance == null) instance = new MyLog();
            }
        }
        return instance;
    }

    public void setPriority(Level level) {
        this.nivelMinimo = level;
    }

    public void log(String message, Level level) {
        // Só imprime se o nível da mensagem for >= ao nível mínimo configurado.
        if (level.getPrioridade() >= nivelMinimo.getPrioridade()) {
            System.out.println("[" + level + "] " + message);
        }
        // Caso contrário, silenciosamente ignora.
    }
}

// Uso:
MyLog logger = MyLog.getInstance();
logger.setPriority(MyLog.Level.WARNING);
logger.log("Sistema iniciado.", MyLog.Level.INFORMATION); // ignorado
logger.log("Disco quase cheio.", MyLog.Level.WARNING);    // impresso
logger.log("Falha crítica!",    MyLog.Level.ERROR);       // impresso
```

**Por que funciona:** O enum com valor inteiro permite comparar níveis numericamente. O Singleton garante que `setPriority()` afete todos os pontos do sistema. O Double-Checked Locking garante segurança em ambientes multi-thread.

---

### Gabarito 2 — Factory Method: Exportador de Dados

```java
// Produto
public interface Exportador {
    String exportar(List<String> dados);
}

// Produtos Concretos
public class ExportadorJSON implements Exportador {
    @Override
    public String exportar(List<String> dados) {
        return "{\"dados\": [" + dados.stream()
               .map(d -> "\"" + d + "\"")
               .collect(java.util.stream.Collectors.joining(", ")) + "]}";
    }
}

public class ExportadorXML implements Exportador {
    @Override
    public String exportar(List<String> dados) {
        StringBuilder sb = new StringBuilder("<dados>");
        for (String d : dados) sb.append("<item>").append(d).append("</item>");
        return sb.append("</dados>").toString();
    }
}

// Criador abstrato
public abstract class ExportadorService {
    protected abstract Exportador criarExportador(); // Factory Method

    public String processar(List<String> dados) {
        return criarExportador().exportar(dados);
    }
}

// Criadores concretos
public class JSONExportadorService extends ExportadorService {
    @Override protected Exportador criarExportador() { return new ExportadorJSON(); }
}

public class XMLExportadorService extends ExportadorService {
    @Override protected Exportador criarExportador() { return new ExportadorXML(); }
}

// Uso:
List<String> dados = List.of("Alice", "Bruno", "Carla");
ExportadorService json = new JSONExportadorService();
System.out.println(json.processar(dados));
// {"dados": ["Alice", "Bruno", "Carla"]}

ExportadorService xml = new XMLExportadorService();
System.out.println(xml.processar(dados));
// <dados><item>Alice</item><item>Bruno</item><item>Carla</item></dados>
```

**Por que funciona:** Para adicionar CSV, basta criar `ExportadorCSV` e `CSVExportadorService` — nenhuma classe existente precisa mudar. Isso respeita o Princípio Aberto-Fechado.

---

### Gabarito 3 — Builder: Requisição HTTP

```java
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {
    private final String url;
    private final String method;
    private final Map<String, String> headers;
    private final String body;
    private final int timeout;

    private HttpRequest(Builder b) {
        this.url     = b.url;
        this.method  = b.method;
        this.headers = Collections.unmodifiableMap(b.headers);
        this.body    = b.body;
        this.timeout = b.timeout;
    }

    @Override
    public String toString() {
        return method + " " + url + " (timeout=" + timeout + "s)"
               + "\nHeaders: " + headers
               + (body != null ? "\nBody: " + body : "");
    }

    public static class Builder {
        private final String url;
        private String method = "GET";
        private final Map<String, String> headers = new HashMap<>();
        private String body = null;
        private int timeout = 30;

        public Builder(String url) {
            if (url == null || url.isBlank())
                throw new IllegalStateException("URL não pode ser vazia.");
            this.url = url;
        }

        public Builder method(String method) { this.method = method; return this; }
        public Builder header(String key, String value) { headers.put(key, value); return this; }
        public Builder body(String body) { this.body = body; return this; }
        public Builder timeout(int segundos) { this.timeout = segundos; return this; }

        public HttpRequest build() { return new HttpRequest(this); }
    }
}

// Uso:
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
```

**Por que funciona:** O construtor privado do produto e o Builder como único caminho de construção garantem que objetos inválidos (sem URL) nunca sejam criados. A interface fluente torna o código legível como uma "declaração" da requisição.

---

### Gabarito 4 — Facade: Sistema de Pagamento

```java
// Subsistemas
class ValidadorCartao {
    public boolean validar(String numero) {
        System.out.println("Validando cartão " + numero + "...");
        return numero != null && numero.length() == 16;
    }
}

class ProcessadorPagamento {
    public String processar(double valor) {
        String id = "TXN-" + System.currentTimeMillis();
        System.out.println("Processando R$ " + valor + " → " + id);
        return id;
    }
}

class EnviadorRecibo {
    public void enviar(String email, String transacaoId) {
        System.out.println("Recibo " + transacaoId + " enviado para " + email);
    }
}

// Facade
public class PagamentoFacade {
    private final ValidadorCartao validador         = new ValidadorCartao();
    private final ProcessadorPagamento processador  = new ProcessadorPagamento();
    private final EnviadorRecibo enviador           = new EnviadorRecibo();

    public boolean pagar(String cartao, double valor, String email) {
        if (!validador.validar(cartao)) {
            System.out.println("Pagamento recusado: cartão inválido.");
            return false;
        }
        String transacaoId = processador.processar(valor);
        enviador.enviar(email, transacaoId);
        return true;
    }
}

// Uso:
PagamentoFacade facade = new PagamentoFacade();
facade.pagar("1234567890123456", 199.90, "ana@email.com");
// O cliente não sabe da existência de ValidadorCartao, ProcessadorPagamento ou EnviadorRecibo.
```

**Por que funciona:** O cliente interage com apenas um método. Se o subsistema de validação trocar de fornecedor, só a Facade precisa mudar — o código cliente permanece intacto.

---

### Gabarito 5 — Decorator: Sistema de Texto

```java
// Componente
public interface TextoFormatado {
    String getTexto();
}

// Concreto
public class TextoSimples implements TextoFormatado {
    private final String texto;
    public TextoSimples(String texto) { this.texto = texto; }
    @Override public String getTexto() { return texto; }
}

// Decorador base
public abstract class TextoDecorador implements TextoFormatado {
    protected final TextoFormatado componente;
    public TextoDecorador(TextoFormatado c) { this.componente = c; }
}

// Decoradores concretos
public class NegritoDecorador extends TextoDecorador {
    public NegritoDecorador(TextoFormatado c) { super(c); }
    @Override public String getTexto() { return "**" + componente.getTexto() + "**"; }
}

public class ItalicoDecorador extends TextoDecorador {
    public ItalicoDecorador(TextoFormatado c) { super(c); }
    @Override public String getTexto() { return "_" + componente.getTexto() + "_"; }
}

public class SublinhadoDecorador extends TextoDecorador {
    public SublinhadoDecorador(TextoFormatado c) { super(c); }
    @Override public String getTexto() { return "__" + componente.getTexto() + "__"; }
}

public class MaiusculoDecorador extends TextoDecorador {
    public MaiusculoDecorador(TextoFormatado c) { super(c); }
    @Override public String getTexto() { return componente.getTexto().toUpperCase(); }
}

// Uso:
TextoFormatado t = new MaiusculoDecorador(
                       new NegritoDecorador(
                           new TextoSimples("olá")));
System.out.println(t.getTexto()); // **OLÁ**

TextoFormatado t2 = new SublinhadoDecorador(
                        new ItalicoDecorador(
                            new NegritoDecorador(
                                new TextoSimples("design patterns"))));
System.out.println(t2.getTexto()); // ___**design patterns**___
```

**Por que funciona:** Cada decorador chama `componente.getTexto()` e adiciona sua transformação. Como todos implementam `TextoFormatado`, podem ser empilhados indefinidamente sem criar subclasses combinatórias.

---

### Gabarito 6 — State: Semáforo

```java
// Interface
public interface EstadoSemaforo {
    void avancar(Semaforo semaforo);
    String getCor();
}

// Contexto
public class Semaforo {
    private EstadoSemaforo estado;

    public Semaforo() { this.estado = new Verde(); } // estado inicial

    public void setEstado(EstadoSemaforo e) { this.estado = e; }

    public void avancar() {
        System.out.print("Estado atual: " + estado.getCor() + " → ");
        estado.avancar(this);
    }

    public String getEstado() { return estado.getCor(); }
}

// Estados Concretos
public class Verde implements EstadoSemaforo {
    @Override
    public void avancar(Semaforo s) {
        System.out.println("Passando para Amarelo. Atenção pedestres!");
        s.setEstado(new Amarelo());
    }
    @Override public String getCor() { return "VERDE"; }
}

public class Amarelo implements EstadoSemaforo {
    @Override
    public void avancar(Semaforo s) {
        System.out.println("Passando para Vermelho. Pedestres podem atravessar!");
        s.setEstado(new Vermelho());
    }
    @Override public String getCor() { return "AMARELO"; }
}

public class Vermelho implements EstadoSemaforo {
    @Override
    public void avancar(Semaforo s) {
        System.out.println("Passando para Verde. Veículos podem avançar!");
        s.setEstado(new Verde());
    }
    @Override public String getCor() { return "VERMELHO"; }
}

// Uso:
Semaforo s = new Semaforo();
s.avancar(); // VERDE → Amarelo
s.avancar(); // AMARELO → Vermelho
s.avancar(); // VERMELHO → Verde
s.avancar(); // VERDE → Amarelo (ciclo recomeça)
```

**Por que funciona:** Cada estado sabe para onde transitar. Adicionar um estado "Piscando" exige apenas uma nova classe, sem tocar nas existentes.

---

### Gabarito 7 — Observer: Sistema de Clima

```java
import java.util.ArrayList;
import java.util.List;

// Interface Observer
public interface ObservadorClima {
    void atualizar(float temperatura, float umidade, float pressao);
}

// Publicador
public class EstacaoMeteorologica {
    private final List<ObservadorClima> observers = new ArrayList<>();
    private float temperatura, umidade, pressao;

    public void inscrever(ObservadorClima o)    { observers.add(o); }
    public void desinscrever(ObservadorClima o) { observers.remove(o); }

    private void notificar() {
        for (ObservadorClima o : observers)
            o.atualizar(temperatura, umidade, pressao);
    }

    // Ao atualizar as medições, todos os inscritos são automaticamente notificados.
    public void setMedicoes(float temp, float umid, float press) {
        this.temperatura = temp;
        this.umidade     = umid;
        this.pressao     = press;
        notificar();
    }
}

// Assinantes
public class DisplayAtual implements ObservadorClima {
    @Override
    public void atualizar(float t, float u, float p) {
        System.out.printf("[DISPLAY] Temp: %.1f°C | Umidade: %.0f%% | Pressão: %.0f hPa%n", t, u, p);
    }
}

public class AlertaChuva implements ObservadorClima {
    @Override
    public void atualizar(float t, float u, float p) {
        if (u > 80) System.out.println("[ALERTA] ☁️ Alta umidade (" + u + "%) — possibilidade de chuva!");
    }
}

public class EstatisticasTempo implements ObservadorClima {
    private float somaTemp = 0;
    private int contagem   = 0;

    @Override
    public void atualizar(float t, float u, float p) {
        somaTemp += t;
        contagem++;
        System.out.printf("[STATS] Média de temperatura: %.1f°C (%d medições)%n", somaTemp / contagem, contagem);
    }
}

// Uso:
EstacaoMeteorologica estacao = new EstacaoMeteorologica();
estacao.inscrever(new DisplayAtual());
estacao.inscrever(new AlertaChuva());
estacao.inscrever(new EstatisticasTempo());

estacao.setMedicoes(28.5f, 65f, 1012f);
estacao.setMedicoes(30.0f, 85f, 1008f); // dispara AlertaChuva
estacao.setMedicoes(26.0f, 70f, 1015f);
```

**Por que funciona:** A estação não conhece os assinantes concretos — apenas a interface. Novos displays ou alertas podem ser adicionados sem modificar a `EstacaoMeteorologica`.

---

## 📌 Dicas para a Prova

| Padrão | Palavra-chave de reconhecimento | Armadilha comum |
|---|---|---|
| Singleton | "instância única", "recurso compartilhado" | Esquecer thread-safety em ambientes concorrentes |
| Factory Method | "subclasse decide o tipo", "delegar criação" | Confundir com Abstract Factory (que cria famílias) |
| Builder | "muitos parâmetros opcionais", "construção passo a passo" | Usar quando um simples construtor basta |
| Facade | "simplificar interface", "camada de integração" | Deixar a fachada crescer e virar um God Object |
| Decorator | "adicionar comportamento em runtime", "embrulhar" | Confundir com herança; lembrar que ambos têm a mesma interface |
| State | "comportamento muda com estado", "eliminar if/switch" | Confundir com Strategy (estados sabem uns dos outros) |
| Observer | "notificar múltiplos", "evento/assinatura" | Esquecer de desinscrever observers e causar memory leak |
