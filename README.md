# Order Checkout - Clean Architecture

API REST de Pedido/Checkout demonstrando **SOLID** e **Clean Architecture (Hexagonal)** com Java 21 e Spring Boot 3.

## Como rodar

```bash
# Compilar e rodar testes
mvn test

# Rodar a aplicação
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

### Endpoints

**Criar pedido**
```bash
curl -X POST http://localhost:8080/api/pedidos \
  -H 'Content-Type: application/json' \
  -d '{"itens":[{"productId":"p1","productName":"Teclado","quantity":1,"unitPrice":299.90}]}'
```

**Processar pagamento**
```bash
curl -X POST http://localhost:8080/api/pedidos/pagamento \
  -H 'Content-Type: application/json' \
  -d '{"pedidoId":"<id-do-pedido>","metodo":"PIX"}'
```

Métodos aceitos: `CARTAO`, `PIX`, `BOLETO`.

---

## Arquitetura

O projeto segue **Clean Architecture** com 4 camadas concêntricas, onde dependências apontam para dentro:

```
controller (entrypoint)
    ↓
application (usecase)
    ↓
domain (regras de negócio puras)
    ↑
infrastructure (implementa portas do domínio)
```

### Camadas

| Camada | Pacote | Responsabilidade | Depende de Spring? |
|---|---|---|---|
| **Domain** | `domain.model`, `domain.port`, `domain.service` | Entidades, regras de negócio, interfaces | Não |
| **Application** | `application.usecase`, `application.dto` | Casos de uso, orquestração | Não |
| **Infrastructure** | `infrastructure.gateway`, `infrastructure.repository`, `infrastructure.config` | Implementações concretas | Sim |
| **Controller** | `controller` | API REST, validação HTTP | Sim |

### Fluxo de uma requisição

```
POST /api/pedidos
  → PedidoController (converte request → DTO de entrada)
    → CriarPedidoUseCase (converte DTOs → entidades de domínio)
      → OrderDomainService (aplica regras de negócio)
        → PedidoRepository (porta/interface no domínio)
          → PedidoRepositoryImpl (implementação em infra)
```

---

## Onde cada princípio SOLID foi aplicado

### SRP — Single Responsibility Principle (Princípio da Responsabilidade Única)

Cada classe tem um único motivo para mudar:

- **`Order`** (`domain/model/Order.java:13`) — representa apenas os dados e estado do pedido
- **`OrderItem`** (`domain/model/OrderItem.java:7`) — representa um item do pedido como um `record` imutável
- **`CriarPedidoUseCase`** — orquestra apenas a criação de pedidos
- **`ProcessarPagamentoUseCase`** — orquestra apenas o processamento de pagamento
- **`PagamentoCartaoGateway`** — trata exclusivamente integração com operadora de cartão
- **`PedidoRepositoryImpl`** — cuida apenas da persistência em memória
- **`GlobalExceptionHandler`** — cuida apenas do tratamento global de exceções

### OCP — Open/Closed Principle (Princípio Aberto/Fechado)

O sistema está **aberto para extensão, fechado para modificação**:

- A interface **`PagamentoGateway`** (`domain/port/PagamentoGateway.java:7`) define o contrato
- Cada método de pagamento é uma nova classe que implementa `PagamentoGateway`:
  - `PagamentoCartaoGateway` (`infrastructure/gateway/PagamentoCartaoGateway.java:9`)
  - `PagamentoPixGateway` (`infrastructure/gateway/PagamentoPixGateway.java:9`)
  - `PagamentoBoletoGateway` (`infrastructure/gateway/PagamentoBoletoGateway.java:9`)
- **Para adicionar um novo método (ex: PayPal):** basta criar `PagamentoPaypalGateway implements PagamentoGateway` e registrá-lo no `BeanConfig` — **nenhum código existente precisa ser alterado**
- A seleção automática ocorre em `OrderDomainService.selecionarGateway()` (`domain/service/OrderDomainService.java:79`), que itera sobre todas as implementações registradas

### LSP — Liskov Substitution Principle (Princípio da Substituição de Liskov)

Qualquer implementação de `PagamentoGateway` pode substituir outra sem quebrar o sistema:

- `OrderDomainService` (`domain/service/OrderDomainService.java:42`) recebe `List<PagamentoGateway>` e chama `gateway.processar(payment)` sem saber qual implementação concreta está sendo usada
- O contrato `PagamentoGateway.processar(Payment): Payment` é respeitado por todas as implementações — todas retornam um `Payment` com status apropriado
- Isso é verificado pelo teste `OrderDomainServiceTest.deveProcessarPagamentoCartao()` — qualquer gateway poderia ser usado no lugar

### ISP — Interface Segregation Principle (Princípio da Segregação de Interfaces)

Interfaces pequenas e específicas, sem métodos desnecessários:

- **`PagamentoGateway`** (`domain/port/PagamentoGateway.java:7-10`) — apenas 2 métodos:
  - `processar(Payment): Payment`
  - `metodoSuportado(): PaymentMethod`
- **`PedidoRepository`** (`domain/port/PedidoRepository.java:6-9`) — apenas 2 métodos:
  - `salvar(Order): Order`
  - `buscarPorId(String): Optional<Order>`

Nenhuma interface obriga implementações a depender de métodos que não usam. Cada gateway de pagamento implementa exatamente o que precisa — por exemplo, `PagamentoCartaoGateway` não precisa saber sobre repositórios.

### DIP — Dependency Inversion Principle (Princípio da Inversão de Dependência)

Módulos de alto nível **não dependem** de módulos de baixo nível; ambos dependem de abstrações:

- **`OrderDomainService`** (domínio, alto nível) depende de `PedidoRepository` e `PagamentoGateway` — ambas são **interfaces definidas no domínio** (`domain/port/`)
- **`PedidoRepositoryImpl`** (infra, baixo nível) **implementa** `PedidoRepository` — a dependência está invertida
- **`BeanConfig`** (`infrastructure/config/BeanConfig.java:1`) é o ponto de composição onde as implementações concretas são injetadas nas abstrações
- O domínio (`domain/`) **não tem nenhuma dependência de Spring** — apenas Java puro e interfaces
- Os use cases (`application/`) também não dependem de Spring — recebem suas dependências via construtor

---

## Decisões técnicas

| Decisão | Motivo |
|---|---|
| **Domínio sem Spring** | Demonstra DIP — regras de negócio não dependem de framework |
| **Records Java** (`OrderItem`, `Payment`, DTOs) | Imutabilidade, clareza, menos boilerplate que classes com getters/setters |
| **`ConcurrentHashMap` como store** | Armazenamento em memória thread-safe, sem dependência de banco real |
| **DTOs separados por camada** | `controller.request` (validação HTTP) ≠ `application.dto` (casos de uso) evita vazamento de conceitos entre camadas |
| **`@RestControllerAdvice`** | Tratamento centralizado de exceções com mapeamento para HTTP status codes |
| **BeanConfig como Composition Root** | Único ponto onde as dependências são conectadas — facilita testes e futura migração |
| **Maven + Spring Boot 3.4** | Stack canônica para projetos Spring modernos com Java 21 |
| **Construtor manual vs `@Autowired`** | Injeção via construtor facilita testes unitários (sem precisar de container Spring) |

---

## Estrutura de diretórios

```
src/main/java/com/example/checkout/
├── domain/
│   ├── model/           # Entidades e enums (Order, Payment, OrderItem)
│   ├── port/            # Interfaces (PedidoRepository, PagamentoGateway)
│   └── service/         # Serviço de domínio (OrderDomainService)
├── application/
│   ├── dto/             # DTOs de entrada/saída dos use cases
│   └── usecase/         # Casos de uso (CriarPedidoUseCase, ProcessarPagamentoUseCase)
├── infrastructure/
│   ├── config/          # Configuração Spring (BeanConfig)
│   ├── gateway/         # Implementações de PagamentoGateway
│   └── repository/      # Implementação de PedidoRepository (in-memory)
├── controller/
│   ├── request/         # DTOs de requisição REST com validação
│   ├── response/        # DTOs de resposta REST
│   └── exception/       # GlobalExceptionHandler + ErroResponse
└── CheckoutApplication.java

src/test/java/com/example/checkout/
├── domain/              # Testes do serviço de domínio
├── application/         # Testes dos use cases
└── controller/          # Testes da camada REST
```
