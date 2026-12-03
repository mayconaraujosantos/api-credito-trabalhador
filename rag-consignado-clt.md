# Base de Conhecimento (RAG): API de Empréstimo Consignado CLT

## 1. Contexto e Objetivo do Projeto
- **Domínio:** Simulação, análise de margem e contratação de empréstimo consignado privado (CLT), inspirado no fluxo do programa Crédito do Trabalhador.
- **Finalidade:** Projeto de estudo e portfólio implementando arquitetura limpa, regras financeiras reais e segurança moderna.
- **Stack Tecnológica:**
  - **Linguagem:** Java 21 (LTS) — uso de `Records` para DTOs, `Pattern Matching`, `Sealed Interfaces` para estados do contrato e `Virtual Threads` habilitadas (`spring.threads.virtual.enabled=true`).
  - **Framework:** Spring Boot 4.x (baseado no Spring Framework 7 e Jakarta EE 11).
  - **Segurança:** Spring Security 7.x (autenticação stateless via JWT / OAuth2 Resource Server e configuração modular via Lambda DSL).
  - **Persistência:** Spring Data JPA + PostgreSQL (ou H2 em memória para testes rápidos) + Flyway para migrações.
  - **Resiliência e Clientes HTTP:** Declarative HTTP Clients (`@HttpExchange`) do Spring Framework 7 para simular integrações externas (ex.: consulta fictícia de dados trabalhistas/eSocial e averbação).

---

## 2. Regras de Negócio do Consignado CLT

### 2.1. Elegibilidade do Trabalhador
1. Vínculo empregatício ativo sob regime CLT (setor privado, doméstico, rural ou empregado de MEI).
2. Idade mínima de 18 anos.
3. Possuir margem consignável disponível maior que zero.
4. Autorização explícita (consentimento LGPD/Open Finance) para consulta dos dados da folha de pagamento antes da simulação.

### 2.2. Cálculo de Margem Consignável
- **Limite Legal:** A soma das parcelas mensais de empréstimos consignados não pode ultrapassar **35%** da remuneração líquida disponível.
- **Fórmula:**
  \[\text{Margem Total} = \text{Salário Líquido} \times 0,35\]
  \[\text{Margem Disponível} = \text{Margem Total} - \sum \text{Parcelas Ativas}\]
- **Regra de Bloqueio:** Se `valorParcelaSimulada > margemDisponivel`, a proposta deve ser rejeitada ou ajustada automaticamente para o valor máximo permitido.

### 2.3. Cálculo Financeiro da Parcela (Tabela Price)
- O cálculo das parcelas fixas utiliza o sistema francês de amortização (Tabela Price):
  \[PMT = PV \times \frac{i \times (1 + i)^n}{(1 + i)^n - 1}\]
  - PMT: Valor da parcela mensal.
  - PV: Valor presente (montante solicitado pelo trabalhador).
  - i: Taxa de juros mensal (ex.: `0.0185` para 1,85% a.m.).
  - n: Prazo em meses (ex.: `6` a `48` meses).
- **Garantia Colateral (Opcional no modelo):** Registro de até 10% do saldo do FGTS + 100% da multa rescisória (40%) como garantia vinculada ao contrato.

### 2.4. Máquina de Estados do Contrato
O ciclo de vida de uma solicitação segue estritamente a ordem:
`SIMULADO` -> `AGUARDANDO_AUTORIZACAO_DADOS` -> `EM_ANALISE` -> `APROVADO` (ou `REPROVADO`) -> `AVERBADO` -> `LIQUIDADO` (ou `CANCELADO`).

---

## 3. Modelo de Domínio (Entidades Principais)

### 3.1. `Trabalhador`
- `id` (UUID)
- `cpf` (String, único, validado)
- `nomeCompleto` (String)
- `salarioLiquido` (BigDecimal - precisão `15,2`)
- `dataAdmissao` (LocalDate)
- `empregadorCnpj` (String)
- `consentimentoAtivo` (boolean)

### 3.2. `ContratoConsignado`
- `id` (UUID)
- `trabalhadorId` (UUID - FK)
- `valorSolicitado` (BigDecimal)
- `valorParcela` (BigDecimal)
- `taxaJurosMensal` (BigDecimal)
- `quantidadeParcelas` (Integer)
- `cetAnual` (BigDecimal - Custo Efetivo Total)
- `status` (Enum / Sealed Hierarchy)
- `dataCriacao` (Instant)
- `dataAverbacao` (Instant, nullable)

### 3.3. `ParcelaDesconto` (Simulação de Folha)
- `id` (UUID)
- `contratoId` (UUID - FK)
- `numeroParcela` (Integer)
- `competencia` (YearMonth — ex.: `2026-12`)
- `valor` (BigDecimal)
- `statusDesconto` (`PENDENTE`, `DESCONTADO_FOLHA`, `INADIMPLENTE_DESLIGAMENTO`)

---

## 4. Especificação da API REST (`/api/v1`)

| Método | Endpoint | Role / Permissão | Descrição |
| :--- | :--- | :--- | :--- |
| `POST` | `/atendimentos` | `ROLE_TRABALHADOR` | Inicia o atendimento no parceiro e lista os bancos disponíveis para autorização. |
| `POST` | `/atendimentos/{atendimentoId}/bancos/{bancoId}/autorizacao` | `ROLE_TRABALHADOR` | Inicia a autorização do cliente no banco (OTP/link/WhatsApp). |
| `POST` | `/atendimentos/{atendimentoId}/bancos/{bancoId}/autorizar` | `ROLE_TRABALHADOR` | Confirma a autorização com o código OTP e libera as ofertas. |
| `GET` | `/atendimentos/{atendimentoId}/bancos/{bancoId}/ofertas` | `ROLE_TRABALHADOR` | Consulta o status da autorização e as ofertas (polling). |
| `POST` | `/auth/token` | `PUBLIC` | Autentica usuário/cliente e retorna JWT. |
| `POST` | `/trabalhadores/{cpf}/consentimento` | `ROLE_TRABALHADOR` | Registra autorização para consulta de margem. |
| `GET` | `/trabalhadores/{cpf}/margem` | `ROLE_TRABALHADOR`, `ROLE_ANALISTA` | Retorna salário líquido, margem total (35%) e disponível. |
| `POST` | `/simulacoes` | `ROLE_TRABALHADOR` | Calcula parcelas, CET e valida margem sem persistir contrato. |
| `POST` | `/contratos` | `ROLE_TRABALHADOR` | Formaliza a solicitação e reserva a margem consignável. |
| `PATCH` | `/contratos/{id}/averbar` | `ROLE_SISTEMA_FOLHA` | Confirma averbação do desconto em folha e libera crédito. |
| `POST` | `/folha/processar-lote` | `ROLE_SISTEMA_FOLHA` | Simula o fechamento mensal do holerite e baixa parcelas. |

---

## 5. Diretrizes de Implementação (Spring Boot 4 + Spring Security 7)

### 5.1. Boas Práticas Java 21 & Spring Boot 4
- **Precisão Monetária:** Nunca usar `double` ou `float`. Utilizar `BigDecimal` com `MathContext.DECIMAL128` e arredondamento `RoundingMode.HALF_EVEN` (arredondamento bancário).
- **DTOs Imutáveis:** Usar `public record SimulacaoRequest(...)` com anotações de Bean Validation 3.1 (`@NotNull`, `@Positive`, `@Min`, `@Max`).
- **Null-Safety:** Utilizar anotações JSpecify (`@Nullable`, `@NullMarked`) adotadas nativamente no Spring Framework 7 / Spring Boot 4.
- **Tratamento Global de Erros:** Implementar `@RestControllerAdvice` retornando o padrão RFC 9457 (`ProblemDetail`) nativo do Spring.

### 5.2. Padrões Obrigatórios do Spring Security 7
- **Proibido usar APIs removidas:** Não utilizar `.and()`, `authorizeRequests()` ou `AntPathRequestMatcher` (removidos no Spring Security 7).
- **Lambda DSL Obrigatória:** Configurar `HttpSecurity` exclusivamente via expressões lambda:
  ```java
  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
      return http
          .csrf(AbstractHttpConfigurer::disable)
          .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
          .authorizeHttpRequests(auth -> auth
              .requestMatchers("/api/v1/auth/**", "/actuator/health").permitAll()
              .requestMatchers("/api/v1/folha/**").hasRole("SISTEMA_FOLHA")
              .anyRequest().authenticated()
          )
          .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
          .build();
  }
  ```
- **Hashing de Senhas:** Preferir `Argon2Password4jPasswordEncoder` ou `BCryptPasswordEncoder` (suporte nativo a Password4j no Spring Security 7).
- **Segurança por Método:** Habilitar `@EnableMethodSecurity` para validar com `@PreAuthorize("#cpf == authentication.name")` se o trabalhador está consultando apenas a própria margem.

### 5.3. Segurança Implementada (JWT HS256)
- **Token:** `POST /api/v1/auth/token` autentica via `AuthenticationManager` + `DaoAuthenticationProvider` e emite um JWT HS256 com `iss`, `sub`, `roles` e `exp`.
- **Verificação:** `oauth2ResourceServer().jwt(...)` valida assinatura, `issuer` e expiração; o claim `roles` vira autoridades `ROLE_*` via `JwtAuthenticationConverter`.
- **Beans:** `JwtConfig` define `JwtEncoder`/`JwtDecoder` com a mesma chave de `JwtProperties` (`security.jwt.secret`, mínimo 32 bytes) e `PasswordEncoder` (BCrypt).
- **Usuários persistidos:** a tabela `usuarios` (migration `V2`) guarda a senha em hash BCrypt e as roles. `UsuarioDetailsService` (Spring Security) lê o cadastro pela porta `UsuarioRepositoryPort`, implementada por `UsuarioPersistenceAdapter`/`UsuarioJpaRepository` em `infrastructure/adapter/out/persistence/usuario`. O domínio `Usuario` é Java puro.
- **Seed dev/teste:** `UsuarioSeedConfig` (`@Profile("!prod")`) cria a credencial inicial de `security.usuario.*` se ela não existir, hasheando a senha. Em produção não roda.
- **Erros:** `authenticationEntryPoint` e `accessDeniedHandler` são aplicados tanto em `exceptionHandling` quanto no `oauth2ResourceServer` — necessário porque o `BearerTokenAuthenticationFilter` trata token inválido pela sua própria cadeia. Respostas `401`/`403` em `application/problem+json`.
- **Produção:** `JWT_SECRET` é obrigatório; `application.yml` traz apenas um valor de desenvolvimento.


---

## 6. Estrutura de Pacotes (Arquitetura Hexagonal)

```text
com.estudo.consignado
├── ApiConsigCltApplication.java   # bootstrap / @SpringBootApplication
│
├── domain/                        # núcleo — Java puro (sem Spring, JPA ou Jackson)
│   ├── model/                     # Entidades, Value Objects (CPF, Dinheiro) e Sealed States
│   ├── exception/                 # Exceções de domínio (MargemInsuficienteException)
│   └── service/                   # Regras puras: CalculadoraPriceService, MargemService
│
├── application/                   # casos de uso (orquestração)
│   ├── port/
│   │   ├── in/                    # portas de entrada (contratos dos casos de uso)
│   │   └── out/                   # portas de saída (repositórios, integrações)
│   └── service/                   # SimularConsignadoService, ContratarConsignadoService, AverbacaoService
│
└── infrastructure/
    ├── config/                    # Security 7, OpenAPI, Virtual Threads, beans
    └── adapter/
        ├── in/web/                # adapters de entrada (controllers)
        │   ├── openapi/           # GERADO pelo OpenAPI Generator — não editar
        │   └── mapper/            # DTO gerado <-> domínio
        └── out/                   # adapters de saída
            ├── persistence/       # JPA: entidades, Spring Data repositories, mappers
            └── integration/       # Declarative HTTP Clients (@HttpExchange) — Hiperban; eSocial/Caixa fictícios
```

**Regra de dependência:** `infrastructure → application → domain`. O domínio não conhece
framework; os casos de uso dependem apenas de portas, e as implementações (JPA, HTTP clients,
controllers) são adapters plugados via configuração.

**Integração externa (Hiperban — Consignado CLT):** a API do parceiro é um adapter de saída
(`infrastructure/adapter/out/integration/hiperban`) atrás da porta `HiperbanPort`, cobrindo
iniciar atendimento, iniciar autorização, autorizar por OTP e consultar ofertas (polling). O contrato
responde **HTTP 200 até em erro**, então o adapter decide por `success` e separa
`IntegracaoRecusadaException` (negócio, com `error_code`) de `IntegracaoIndisponivelException`
(timeout/4xx/5xx). DTOs do parceiro (snake_case) nunca cruzam a fronteira: o mapper converte para
`Atendimento`, `Banco`, `AtendimentoId`, `BancoId`, `TipoAutorizacao` (sealed, com `Desconhecido`
para tipos novos), `StatusAutorizacao` e `Oferta`. Valores monetários usam `BigDecimal`/`Dinheiro`
(os `format: double` da spec são desserializados direto como `BigDecimal`); a API key fica só no
backend via `HIPERBAN_API_KEY`.

**Adapter de entrada (web):** `AtendimentosController` implementa a interface `AtendimentosApi`
gerada a partir do contrato e expõe o fluxo completo sob `/api/v1/atendimentos`: criação do
atendimento, início da autorização, confirmação por OTP e polling de ofertas. O
`AtendimentoWebMapper` converte DTO↔domínio e o `ApiExceptionHandler` traduz erros para RFC 9457
(`application/problem+json`): `422` para recusa de negócio, `502` para indisponibilidade do parceiro
e `400` para payload inválido. O prefixo `/api/v1` é aplicado aos controllers em `WebConfig` (sem
afetar Swagger/Actuator).

**Testes** espelham a mesma árvore em `src/test/java`: `domain/` e `application/` com testes
unitários (sem Spring) e fakes das portas, `infrastructure/` com slice tests e `@SpringBootTest`.
`HexagonalArchitectureTest` (ArchUnit) falha o build se a regra de dependência for quebrada.

    