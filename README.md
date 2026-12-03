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
| Persistência | Spring Data JPA + PostgreSQL (H2 em memória por padrão) + Flyway |
| Resiliência/Integração | Declarative HTTP Clients (`@HttpExchange`) |
| Observabilidade | Spring Boot Actuator |

## Requisitos

- JDK 21 (o build usa *toolchain* 21; com SDKMAN o arquivo `.sdkmanrc` já fixa a versão)
- Nenhuma instalação de Gradle é necessária (wrapper incluído)

```bash
sdk env install   # instala a JDK definida no .sdkmanrc
sdk env           # ativa a JDK 21 na sessão atual
```

## Como executar

```bash
# Ambiente padrão (H2 em memória, banco zerado a cada start)
./gradlew bootRun

# Ambiente com PostgreSQL
DB_HOST=localhost DB_NAME=consig DB_USER=consig DB_PASSWORD=consig \
  ./gradlew bootRun --args='--spring.profiles.active=prod'
```

Aplicação sobe em `http://localhost:8080`; health check em `/actuator/health`.

### Build e testes

```bash
./gradlew build      # compila + testa + gera o jar em build/libs
./gradlew test       # apenas os testes
./gradlew clean      # limpa artefatos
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
            └── integration/       # @HttpExchange clients (eSocial/Caixa fictícios)
```

Regras do projeto:

- `domain` e `application` não importam `org.springframework`, `jakarta.persistence` nem `com.fasterxml.jackson`.
- Casos de uso dependem apenas de `domain` + portas (`application/port/out`); as implementações ficam em `infrastructure/adapter/out`.
- Controllers implementam as interfaces geradas em `infrastructure/adapter/in/web/openapi` e convertem DTOs para o domínio via mapper.

### Testes (espelho da arquitetura)

```text
src/test/java/com/estudo/consignado
├── HexagonalArchitectureTest.java          # ArchUnit: quebra de regra = build vermelho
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

A spec [`src/main/resources/openapi/api-consig-clt-v1.yaml`](./src/main/resources/openapi/api-consig-clt-v1.yaml) é a fonte de verdade do contrato (OpenAPI 3.0.3). Interfaces de controller e DTOs são **gerados no build** — não edite nada em `build/generated/openapi`.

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
    inputSpec = file('src/main/resources/openapi/api-consig-clt-v1.yaml').path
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

> ⚠️ O plugin ainda usa APIs do Gradle marcadas como deprecated: o build emite o aviso *"incompatible with Gradle 10"*. O wrapper está fixado em Gradle 9.9.3, então não há impacto hoje.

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
