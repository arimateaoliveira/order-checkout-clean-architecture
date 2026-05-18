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

### Diagrama C4 — Nível de Componentes

```mermaid
flowchart TB
    subgraph external["🌐 Externo"]
        Client["Cliente HTTP<br/>(REST API Consumer)"]
    end

    subgraph spring["⚙️ Spring Boot Application — Order Checkout"]
        subgraph ctrl["Camada Controller"]
            PC["PedidoController<br/><i>controller/</i><br/>Converte HTTP ↔ DTOs uso"]
        end

        subgraph app["Camada Application (Use Cases)"]
            CPU["CriarPedidoUseCase<br/><i>application/usecase/</i>"]
            PPU["ProcessarPagamentoUseCase<br/><i>application/usecase/</i>"]
        end

        subgraph domain["Camada Domain — Regras de Negócio Puras"]
            ODS["OrderDomainService<br/><i>domain/service/</i><br/>Orquestra pedido + pagamento"]
            subgraph ports["Portas (Interfaces) ⬅ DIP"]
                PR["<<interface>><br/>PedidoRepository<br/><i>domain/port/</i>"]
                PG["<<interface>><br/>PagamentoGateway<br/><i>domain/port/</i>"]
            end
            subgraph entities["Entidades"]
                O["Order"]
                P["Payment"]
                OI["OrderItem"]
            end
        end

        subgraph infra["Camada Infrastructure"]
            PRI["PedidoRepositoryImpl<br/><i>infra/repository/</i><br/>ConcurrentHashMap"]
            subgraph gateways["Implementações — OCP + LSP + ISP"]
                PgC["PagamentoCartaoGateway<br/><i>infra/gateway/</i>"]
                PgPX["PagamentoPixGateway<br/><i>infra/gateway/</i>"]
                PgBL["PagamentoBoletoGateway<br/><i>infra/gateway/</i>"]
            end
            BC["BeanConfig<br/><i>infra/config/</i><br/>Composition Root"]
        end
    end

    Client -->|"POST /api/pedidos"| PC
    Client -->|"POST /api/pedidos/pagamento"| PC

    PC -->|"executar(input)"| CPU
    PC -->|"executar(input)"| PPU

    CPU -->|"criarPedido(itens)"| ODS
    PPU -->|"processarPagamento(id, metodo)"| ODS

    ODS -->|"salvar() / buscarPorId()"| PR
    ODS -->|"processar() / metodoSuportado()"| PG
    ODS --> O
    ODS --> P
    ODS --> OI

    PRI -.->|"implementa"| PR
    PgC -.->|"implementa"| PG
    PgPX -.->|"implementa"| PG
    PgBL -.->|"implementa"| PG

    BC -.- PRI
    BC -.- PgC
    BC -.- PgPX
    BC -.- PgBL

    %% Estilos C4
    style Client fill:#08427B,color:#fff,stroke:#052E56
    style PC fill:#1168BD,color:#fff,stroke:#0D4F8C
    style CPU fill:#1168BD,color:#fff,stroke:#0D4F8C
    style PPU fill:#1168BD,color:#fff,stroke:#0D4F8C
    style ODS fill:#F5A623,color:#fff,stroke:#D4891A
    style PR fill:#F5A623,color:#fff,stroke:#D4891A,stroke-dasharray: 5 5
    style PG fill:#F5A623,color:#fff,stroke:#D4891A,stroke-dasharray: 5 5
    style O fill:#F5A623,color:#fff,stroke:#D4891A
    style P fill:#F5A623,color:#fff,stroke:#D4891A
    style OI fill:#F5A623,color:#fff,stroke:#D4891A
    style PRI fill:#7B7B7B,color:#fff,stroke:#5A5A5A
    style PgC fill:#7B7B7B,color:#fff,stroke:#5A5A5A
    style PgPX fill:#7B7B7B,color:#fff,stroke:#5A5A5A
    style PgBL fill:#7B7B7B,color:#fff,stroke:#5A5A5A
    style BC fill:#7B7B7B,color:#fff,stroke:#5A5A5A
    style ctrl fill:#E8F0FE,stroke:#1168BD,stroke-width:2px
    style app fill:#E8F5E9,stroke:#2E7D32,stroke-width:2px
    style domain fill:#FFF3E0,stroke:#F5A623,stroke-width:2px
    style ports fill:#FFF8E1,stroke:#F5A623,stroke-width:1px,stroke-dasharray: 5 5
    style entities fill:#FFF8E1,stroke:#F5A623,stroke-width:1px
    style infra fill:#F5F5F5,stroke:#757575,stroke-width:2px
    style gateways fill:#EEEEEE,stroke:#9E9E9E,stroke-width:1px,stroke-dasharray: 5 5
    style external fill:#E3F2FD,stroke:#1565C0,stroke-width:2px,color:#0D47A1
    style spring fill:#FAFAFA,stroke:#212121,stroke-width:2px
```

> **Legenda C4:** Azul = Entrypoint/Controller | Amarelo = Domínio (sem dependência de framework) | Cinza = Infraestrutura | Linha tracejada = implementação de interface (DIP) | Linha cheia = chamada direta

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
