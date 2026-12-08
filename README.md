# API Consignado CLT

API REST para simulação, análise de margem e contratação de empréstimo consignado privado (CLT), inspirada no fluxo do programa **Crédito do Trabalhador**.

Projeto de estudo/portfólio com arquitetura limpa, regras financeiras reais (Tabela Price, margem de 35%) e segurança stateless via JWT.

> Base de conhecimento do domínio: [`rag-consignado-clt.md`](./rag-consignado-clt.md)

## Stack

| Camada | Tecnologia |
| :--- | :--- |
| Linguagem | Java 21 (LTS) — Records, Pattern Matching, Sealed Interfaces, Virtual Threads |
| Framework | Spring Boot 4.0.x (Spring Framework 7 / Jakarta EE 11) |
| Build | Gradle 9 (Wrapper) |
| Contrato de API | OpenAPI 3.0.3 (design-first) + OpenAPI Generator (plugin Gradle) |
| Segurança | Spring Security 7 — OAuth2 Resource Server (JWT) + Lambda DSL |
| Persistência | Spring Data JPA + PostgreSQL (H2 em memória nos testes) + Flyway |
| Resiliência/Integração | Declarative HTTP Clients (`@HttpExchange`) |
| Observabilidade | Spring Boot Actuator |
| Documentação | Swagger UI (springdoc-openapi 3) sobre o contrato design-first |

## Requisitos

- JDK 21 (o build usa *toolchain* 21; com SDKMAN o arquivo `.sdkmanrc` já fixa a versão)
- Nenhuma instalação de Gradle é necessária (wrapper incluído)

```bash
sdk env install   # instala a JDK definida no .sdkmanrc
sdk env           # ativa a JDK 21 na sessão atual
```

## Como executar

```bash
# Ambiente padrão (PostgreSQL local; ajuste DB_* se necessário)
make run-dev

# Outro banco/host (ex.: PostgreSQL em outra máquina)
DB_HOST=192.168.1.10 DB_NAME=consignado_db DB_USER=admin DB_PASSWORD=admin123 \
  ./gradlew bootRun
```

Aplicação sobe em `http://localhost:8080`; health check em `/actuator/health`.
Swagger UI em `http://localhost:8080/swagger-ui.html` (contrato em `/v3/api-docs`).

### Autenticação (JWT)

Os endpoints de negócio exigem `Authorization: Bearer <token>`. Para obter o token:

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/token \
  -H 'Content-Type: application/json' \
  -d '{"username":"12345678901","password":"senha123"}'
```

Os usuários agora são persistidos na tabela `usuarios` (migration `V2__create_usuarios.sql`),
com a senha em hash **BCrypt** e as roles em texto. O `UsuarioDetailsService` lê o cadastro pela
porta `UsuarioRepositoryPort`, implementada pelo adapter JPA (`persistence/usuario`).

Em desenvolvimento/teste (`@Profile("!prod")`), o `UsuarioSeedConfig` cria a credencial inicial a
partir de `security.usuario` (`APP_USERNAME` / `APP_PASSWORD` / `APP_ROLES`) apenas se ela ainda não
existir — a senha é hasheada antes de gravar. Em produção o seed **não roda**: os usuários devem ser
provisionados por processo controlado. O segredo HS256 vem de `JWT_SECRET` (mínimo de 32 bytes) e é
obrigatório em produção (`application-prod.yml`). O issuer é `JWT_ISSUER` e o tempo de vida `JWT_TTL`.

O `SecurityConfig` aplica as regras:

| Rota | Acesso |
| :--- | :--- |
| `POST /api/v1/auth/token` | público |
| `/swagger-ui/**`, `/v3/api-docs/**`, `/openapi/**` | público |
| `/actuator/health/**`, `/actuator/info` | público |
| `/api/v1/atendimentos/**` | `ROLE_TRABALHADOR` |
| `/api/v1/folha/**` | `ROLE_SISTEMA_FOLHA` |
| demais rotas | autenticado |

Sem token ou com token inválido a resposta é `401`; com token sem a role exigida, `403` — ambos em
`application/problem+json` (RFC 9457).

### Build e testes

```bash
./gradlew build      # compila + testa + gera o jar em build/libs
./gradlew test       # apenas os testes
./gradlew clean      # limpa artefatos
```

### Flyway (migrations)

As migrations ficam em `src/main/resources/db/migration`. Os comandos utilitários usam o plugin
Gradle do Flyway e as mesmas variáveis `DB_*` da aplicação (ou `DB_URL`):

```bash
make flyway-info       # estado das migrations (aplicadas, pendentes, falhas)
make flyway-migrate    # aplica migrations pendentes
make flyway-validate   # valida checksums/nomes das migrations
make flyway-repair     # remove entradas falhas e realinha checksums
make flyway-baseline   # cria baseline (BASELINE_VERSION=1 por padrão)

# destrutivo: apaga todos os objetos do schema; exige confirmação explícita
make flyway-clean CONFIRM=yes
```

Exemplo apontando para outro banco:

```bash
make flyway-info DB_HOST=192.168.1.10 DB_NAME=consignado_db DB_USER=admin DB_PASSWORD=admin123
```

## Estrutura (Arquitetura Hexagonal)

Ports & Adapters com dependências apontando sempre para dentro:
`infrastructure → application → domain`.

```text
com.estudo.consignado
├── ApiConsigCltApplication.java   # bootstrap / @SpringBootApplication
│
├── domain/                        # núcleo — Java puro (sem Spring, JPA ou Jackson)
│   ├── model/                     # Entidades, Value Objects (CPF, Dinheiro), Sealed States
│   ├── exception/                 # Exceções de domínio (MargemInsuficienteException, ...)
│   └── service/                   # Regras puras: CalculadoraPriceService, MargemService
│
├── application/                   # casos de uso (orquestração)
│   ├── port/
│   │   ├── in/                    # portas de entrada (contratos dos casos de uso)
│   │   └── out/                   # portas de saída (repositórios, integrações)
│   └── service/                   # SimularConsignadoService, ContratarConsignadoService, ...
│
└── infrastructure/
    ├── config/                    # Security 7, OpenAPI, Virtual Threads, beans
    └── adapter/
        ├── in/web/                # adapters de entrada
        │   ├── openapi/           # GERADO pelo OpenAPI Generator — não editar
        │   └── mapper/            # DTO gerado <-> modelo de domínio
        └── out/                   # adapters de saída
            ├── persistence/       # JPA: entidades, Spring Data repositories, mappers
            └── integration/       # clientes @HttpExchange (Hiperban, eSocial/Caixa fictícios)
                └── hiperban/      # ACL: client + mapper + adapter da API de Consignado CLT
```

Regras do projeto:

- `domain` e `application` não importam `org.springframework`, `jakarta.persistence` nem `com.fasterxml.jackson`.
- Casos de uso dependem apenas de `domain` + portas (`application/port/out`); as implementações ficam em `infrastructure/adapter/out`.
- Controllers implementam as interfaces geradas em `infrastructure/adapter/in/web/openapi` e convertem DTOs para o domínio via mapper.

### Testes (espelho da arquitetura)

```text
src/test/java/com/estudo/consignado
├── HexagonalArchitectureTest.java          # ArchUnit: quebra de regra = build vermelho
├── support/                                # fakes das portas de saída (ex.: FakeHiperbanPort)
├── domain/{model,service,exception}/       # unitários, JUnit puro (sem Spring)
├── application/service/                    # unitários com fakes das portas de saída
└── infrastructure/
    ├── ApiConsigCltApplicationTests.java   # smoke test @SpringBootTest
    └── adapter/
        ├── in/web/                         # @WebMvcTest / MockMvc
        └── out/{persistence,integration}/  # @DataJpaTest (H2/Testcontainers), WireMock
```

Estratégia por camada:

- **`domain` / `application`** — testes unitários rápidos, sem contexto Spring; portas de saída substituídas por fakes em memória.
- **`infrastructure`** — testes de integração: slice tests (`@WebMvcTest`, `@DataJpaTest`) para cada adapter e `@SpringBootTest` só para o contexto completo.
- **`HexagonalArchitectureTest`** (ArchUnit 1.4.1) — verifica que `domain` não importa framework, `application` não depende de `infrastructure`, portas são interfaces e adapters de entrada/saída não se conhecem. Enquanto os pacotes estão vazios, as regras usam `allowEmptyShould(true)`; remover quando as camadas forem populadas.
- **`application-test.yml`** + `@ActiveProfiles("test")` — isola os testes do `SPRING_PROFILES_ACTIVE` do shell (H2 em memória).

Migrações versionadas ficam em `src/main/resources/db/migration` (Flyway).

## Contrato da API (design-first)

A spec [`src/main/resources/static/openapi/api-consig-clt-v1.yaml`](./src/main/resources/static/openapi/api-consig-clt-v1.yaml) é a fonte de verdade do contrato (OpenAPI 3.0.3). Interfaces de controller e DTOs são **gerados no build** — não edite nada em `build/generated/openapi`.

O **Swagger UI** (`/swagger-ui.html`) e o `/v3/api-docs` publicam exatamente esse YAML: o
`OpenApiConfig` carrega a spec e a registra como bean `OpenAPI`, em vez de deixar o springdoc
gerar o documento a partir de anotações. Assim o Swagger continua sendo o contrato acordado,
mesmo antes de todos os endpoints estarem implementados. Em produção a documentação fica
desligada (`springdoc.swagger-ui.enabled=false`).

Os controllers da aplicação ficam sob o prefixo versionado `/api/v1` (configurado em
`WebConfig`), igual ao `servers` declarado na spec.

### `openapi-generator-maven-plugin` → Gradle

O plugin Maven `org.openapitools:openapi-generator-maven-plugin` não funciona no Gradle. O equivalente oficial é o plugin do mesmo projeto:

| Maven | Gradle |
| :--- | :--- |
| `org.openapitools:openapi-generator-maven-plugin` | `id 'org.openapi.generator' version '7.28.0'` |
| goal `generate` | task `openApiGenerate` |
| goal `validate` | task `openApiValidate` |
| `<inputSpec>` | `inputSpec` |
| `<generatorName>` / `<library>` | `generatorName` / `library` |
| `<configOptions><x>valor</x></configOptions>` | `configOptions = [x: 'valor']` |
| `<globalProperties>` | `globalProperties = [:]` |
| `<apiPackage>` / `<modelPackage>` | `apiPackage` / `modelPackage` |

Configuração usada neste projeto (`build.gradle`):

```groovy
openApiGenerate {
    generatorName = 'spring'
    library = 'spring-boot'
    inputSpec = file('src/main/resources/static/openapi/api-consig-clt-v1.yaml').path
    outputDir = layout.buildDirectory.dir('generated/openapi').get().asFile.path
    apiPackage = 'com.estudo.consignado.infrastructure.adapter.in.web.openapi'
    modelPackage = 'com.estudo.consignado.infrastructure.adapter.in.web.openapi.model'
    configOptions = [
        interfaceOnly : 'true',   // só interfaces; controllers implementam
        useSpringBoot4: 'true',   // Spring Boot 4 / Jakarta / Security 7
        useJspecify   : 'true',   // @Nullable do JSpecify (Spring Framework 7)
        useTags       : 'true',   // uma interface por tag (AuthApi, ContratosApi, ...)
        // ...
    ]
}
```

O diretório gerado entra no `sourceSets.main.java`, e `compileJava`/`check` dependem de `openApiGenerate`/`openApiValidate`.

Tasks disponíveis:

```bash
./gradlew openApiGenerate    # gera interfaces + models
./gradlew openApiValidate    # valida a spec (roda no ./gradlew build)
./gradlew openApiGenerators  # lista generators disponíveis
./gradlew openApiMeta        # scaffold de um generator customizado
```

Implementar um endpoint = implementar a interface gerada:

```java
@RestController
class ContratosController implements ContratosApi {
    @Override
    public ResponseEntity<ContratoResponse> contratar(@Valid ContratoRequest request) { ... }
}
```

O adapter de entrada do fluxo Hiperban é o `AtendimentosController`, que cobre:

| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/v1/atendimentos` | inicia o atendimento e lista os bancos |
| `POST` | `/api/v1/atendimentos/{atendimentoId}/bancos/{bancoId}/autorizacao` | inicia a autorização (OTP/link/WhatsApp) |
| `POST` | `/api/v1/atendimentos/{atendimentoId}/bancos/{bancoId}/autorizar` | confirma o OTP e libera as ofertas |
| `GET` | `/api/v1/atendimentos/{atendimentoId}/bancos/{bancoId}/ofertas` | polling do status e das ofertas |

Ele converte os DTOs gerados em tipos do domínio, chama os casos de uso e devolve o resultado.
As exceções de negócio/integração são traduzidas para RFC 9457 (`application/problem+json`) pelo
`ApiExceptionHandler`:

| Exceção | HTTP | Significado |
| :--- | :--- | :--- |
| `IntegracaoRecusadaException` | `422` | parceiro recusou a operação (`success:false`) |
| `IntegracaoIndisponivelException` | `502` | timeout, 4xx/5xx ou resposta fora do contrato |
| validação/`IllegalArgumentException` | `400` | payload inválido |

Teste: `AtendimentosControllerTest` (`@WebMvcTest`) cobre mapeamento DTO↔domínio, validação,
polling e os três erros acima.

> ⚠️ O plugin ainda usa APIs do Gradle marcadas como deprecated: o build emite o aviso *"incompatible with Gradle 10"*. O wrapper está fixado em Gradle 9.9.3, então não há impacto hoje.

## Integração com a Hiperban (Consignado CLT)

A [API Pública de Consignado CLT da Hiperban](https://hiperban.com.br/docs/clt) é consumida como
**adapter de saída**. O contrato do parceiro fica isolado em
`infrastructure/adapter/out/integration/hiperban` e o domínio só conhece tipos próprios:

```text
IniciarAtendimentoUseCase ─┐
IniciarAutorizacaoUseCase ─┤
AutorizarBancoUseCase ─────┼──► HiperbanPort (application/port/out)
ConsultarOfertasUseCase ───┘            ▲
                                       │ implementa
                 HiperbanAdapter (adapter/out/integration)  ← client + mapper (ACL)
                                       │
                                       ▼
POST /clt/atendimentos
POST /clt/atendimentos/{atendimento_id}/bancos/{banco_id}/iniciar-autorizacao
POST /clt/atendimentos/{atendimento_id}/bancos/{banco_id}/autorizar
GET  /clt/atendimentos/{atendimento_id}/bancos/{banco_id}   (polling de ofertas)
```

O fluxo completo é: iniciar atendimento → iniciar autorização do banco → cliente conclui a
autorização (link/OTP/WhatsApp) → `autorizar` com o OTP **ou** polling em `consultarBanco` até o
status terminal (`autorizado`, `recusado`, `expirado`) → ofertas liberadas.

A spec do parceiro (`v1.1 · set/2026`) é versionada em
`src/main/resources/openapi/hiperban-clt-v1.1.yaml`. O client é escrito à mão com
`@HttpExchange` porque o `200` do contrato é um `oneOf` **sem discriminador**, o que não gera
um client desserializável no OpenAPI Generator.

Variáveis de ambiente:

| Variável | Descrição | Padrão |
| :--- | :--- | :--- |
| `HIPERBAN_BASE_URL` | URL base da API | sandbox público da Hiperban |
| `HIPERBAN_API_KEY` | API key `hb_test_...` / `hb_live_...` | vazio (só para subir o contexto local) |

> A API key é usada apenas no backend (`Authorization: Bearer ...`), nunca no front nem no git.

### Mock local com Microcks

Para desenvolver e testar sem chamar a Hiperban nem usar uma chave comercial:

```bash
make docker-up    # inicia Microcks, PostgreSQL e API containerizada na porta 8081
make docker-up API_HOST_PORT=8082  # use outra porta se 8081 já estiver ocupada
make docker-down  # para a API e o PostgreSQL, preservando o volume do banco
make mock-down    # para o Microcks
```

O `Dockerfile` faz um build multi-stage com Java 21 e executa a aplicação como usuário
não-root. A API fica disponível em `http://localhost:8081`; o PostgreSQL local usa um volume
Docker, e o mock Microcks continua acessível em `http://localhost:8585`. Os valores padrão
de usuário e senha são apenas para desenvolvimento local; defina variáveis de ambiente antes
de usar em qualquer ambiente compartilhado.

O mock usa o Microcks Uber (container efêmero) e a especificação versionada em
`src/main/resources/openapi/hiperban-clt-v1.1.yaml`. As respostas são baseadas nos exemplos
do contrato e em `qa/mocks/hiperban-api-examples.yaml`, que complementa os exemplos de
interação para o fluxo de atendimento/OTP. `qa/mocks/hiperban-api-metadata.yaml` seleciona
a resposta de sucesso para o CPF de teste `12345678900` e a resposta de erro para outros CPFs.
Apenas título e versão são normalizados numa cópia em `build/` para formar uma URL de mock
simples; a especificação versionada não é alterada. O
mock não representa uma operação real nem substitui a homologação com a chave `hb_test_...`.
O alvo `run-mock` injeta apenas a chave fictícia `local-mock`, ignorada pelo Microcks com
autenticação desativada.

Armadilhas do contrato já cobertas por teste:

- **HTTP 200 sempre** — o adapter decide por `success`: `false` vira `IntegracaoRecusadaException`
  (negócio, preservando `error_code`); timeout/4xx/5xx vira `IntegracaoIndisponivelException` (técnica).
- **Tipos de autorização novos** — `TipoAutorizacao` é `sealed` com `Desconhecido`; um banco novo
  com `tipo` inédito não quebra o fluxo.
- **IDs são strings** (`atd_xyz`, `bmg`) — encapsulados em `AtendimentoId` / `BancoId`.
- **`double` nos valores** — regra do projeto: valores monetários usam `BigDecimal` no domínio.
  O mapper desserializa os campos da spec diretamente como `BigDecimal` (sem passar por `double`)
  e normaliza em `Dinheiro` (duas casas, arredondamento comercial).
- **Status de autorização** — `aguardando | autorizado | recusado | expirado` viram
  `StatusAutorizacao`, com `DESCONHECIDO` para valores futuros; só os três últimos são terminais.
- **Cliente HTTP** — `HttpClient` configurado em HTTP/1.1 e com timeouts de conexão/leitura.

Testes da integração:

- `IniciarAtendimentoServiceTest`, `IniciarAutorizacaoServiceTest`, `AutorizarBancoServiceTest`,
  `ConsultarOfertasServiceTest` — casos de uso com `FakeHiperbanPort`, sem Spring/HTTP.
- `HiperbanAdapterTest` — `@WireMockTest` cobrindo sucesso, `success:false` (`OTP_INVALIDO`),
  erro HTTP, link de autorização, ofertas e polling.
- `HiperbanSandboxIT` — contrato real no sandbox; roda só com `HIPERBAN_API_KEY=hb_test_...`
  (tag `sandbox`, fora do CI padrão).

## Git Flow

Este repositório adota o modelo **Git Flow** (git-flow AVH), já configurado via `git flow init`.

| Branch | Papel |
| :--- | :--- |
| `main` | Código em produção. Recebe apenas merges de `release/*` e `hotfix/*`; cada merge é tagueado. |
| `develop` | Integração contínua. Branch padrão para desenvolvimento. |
| `feature/*` | Novas funcionalidades, sempre criadas a partir de (e mescladas em) `develop`. |
| `release/*` | Estabilização de uma versão; merge em `main` + `develop`. |
| `hotfix/*` | Correções urgentes criadas a partir de `main`; merge em `main` + `develop`. |

Fluxo do dia a dia:

```bash
git flow feature start margem-consignavel   # cria feature/margem-consignavel a partir de develop
# ... commits ...
git flow feature finish margem-consignavel  # merge em develop e remove a branch
```

### Convenção de commits

[Conventional Commits](https://www.conventionalcommits.org/):

```text
<type>(<escopo>): <descrição no imperativo>

feat(margem): calcular margem disponível com parcelas ativas
fix(price): arredondar parcela com HALF_EVEN
docs(rag): documentar máquina de estados do contrato
test(simulacao): cobrir rejeição por margem insuficiente
chore(build): atualizar wrapper do Gradle
```

Tipos aceitos: `feat`, `fix`, `docs`, `test`, `refactor`, `chore`, `build`, `ci`, `perf`.
