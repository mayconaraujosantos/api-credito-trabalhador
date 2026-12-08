# Base de Conhecimento (RAG): API Consignado CLT

> **Estado revisado em 2026-12-08.** Este documento descreve o código e a especificação
> presentes no repositório. Distingue fluxos implementados de operações apenas declaradas
> no contrato. Não trate requisitos legais ou financeiros sem fonte oficial como regras
> implementadas ou validadas.

## 1. Objetivo e estado atual

- **Objetivo do produto:** API de estudo/portfólio para originação de consignado CLT,
  inspirada no programa Crédito do Trabalhador.
- **Fluxo implementado:** autenticação JWT e atendimento/originação via Hiperban:
  criar atendimento, iniciar autorização em um banco, confirmar OTP e consultar ofertas.
- **Ainda não implementado:** cadastro/consulta de trabalhador, margem consignável,
  simulação Price, formalização/averbação de contratos e processamento de folha.
- **Stack:** Java 21, Spring Boot 4, Spring Framework 7, Spring Security 7, Spring Data JPA,
  PostgreSQL, Flyway, Gradle 9 e OpenAPI Generator.
- Java records são usados em DTOs e modelos; `TipoAutorizacao` é uma sealed interface.
  Virtual threads estão habilitadas. Não há uma hierarquia sealed de estados de contrato.

## 2. Fluxos implementados

### 2.1. Autenticação

`POST /api/v1/auth/token` autentica usuário e senha por `AuthenticationManager` e emite
JWT HS256. O token contém `iss`, `sub`, `roles` e expiração. O Resource Server valida a
assinatura, o issuer e a expiração; `JwtAuthenticationConverter` converte `roles` em
autoridades `ROLE_*`.

Usuários são persistidos em `usuarios`. Em perfis diferentes de `prod`, `UsuarioSeedConfig`
cria, se ausente, o usuário definido por `APP_USERNAME`, `APP_PASSWORD` e `APP_ROLES`;
a senha é gravada com BCrypt. Em `prod`, o seed não executa e o provisionamento é externo.
`JWT_SECRET` deve ter ao menos 32 bytes; em produção é obrigatório.

### 2.2. Originação Hiperban

1. Criar atendimento a partir de dados do cliente.
2. Iniciar autorização no banco escolhido; pode ser OTP, link, WhatsApp ou outro tipo.
3. Confirmar autorização com OTP quando aplicável.
4. Consultar o estado de autorização e as ofertas.

O adapter de saída fica em `infrastructure/adapter/out/integration/hiperban` e implementa
a porta `HiperbanPort`. O `HiperbanMapper` traduz os DTOs snake_case do parceiro para modelos
do domínio. A API key é enviada somente pelo backend via `HIPERBAN_API_KEY`.

A Hiperban pode responder HTTP 200 para uma recusa de negócio. O adapter interpreta o campo
`success`: recusas viram `IntegracaoRecusadaException`; falhas de transporte ou respostas
HTTP de erro viram `IntegracaoIndisponivelException`. O adapter web traduz recusa para 422,
indisponibilidade para 502 e entrada inválida para 400, em formato RFC 9457.

No desenvolvimento local, Microcks simula a API parceira. O CPF fixture `12345678900`
seleciona a resposta de sucesso; outros CPFs selecionam a resposta de erro do mock. Esse
fixture é dado sintético de teste e não deve ser enviado à Hiperban real.

## 3. Rotas implementadas e acesso

As rotas abaixo são relativas ao prefixo `/api/v1`:

| Método | Rota | Acesso | Estado |
| --- | --- | --- | --- |
| `POST` | `/auth/token` | Público | Implementada |
| `POST` | `/atendimentos` | `ROLE_TRABALHADOR` | Implementada |
| `POST` | `/atendimentos/{atendimentoId}/bancos/{bancoId}/autorizacao` | `ROLE_TRABALHADOR` | Implementada |
| `POST` | `/atendimentos/{atendimentoId}/bancos/{bancoId}/autorizar` | `ROLE_TRABALHADOR` | Implementada |
| `GET` | `/atendimentos/{atendimentoId}/bancos/{bancoId}/ofertas` | `ROLE_TRABALHADOR` | Implementada |

Swagger, `/v3/api-docs/**`, `/openapi/**`, health e info do Actuator são públicos.
`/api/v1/folha/**` exige `ROLE_SISTEMA_FOLHA`; as demais rotas `/api/v1/**` exigem
autenticação. As regras atuais são URL-based. `@EnableMethodSecurity` e verificações de
propriedade de recursos por `@PreAuthorize` não estão implementados.

## 4. Contrato declarado, ainda sem implementação

O contrato design-first em `src/main/resources/static/openapi/api-consig-clt-v1.yaml`
também declara:

- `POST /trabalhadores/{cpf}/consentimento`;
- `GET /trabalhadores/{cpf}/margem`;
- `POST /simulacoes`;
- `POST /contratos`;
- `PATCH /contratos/{id}/averbar`;
- `POST /folha/processar-lote`.

Essas operações têm definição no OpenAPI, mas não possuem controllers e casos de uso
implementados. A geração de interfaces/DTOs a partir da especificação não significa que
uma rota tenha comportamento funcional. Antes de anunciá-las como disponíveis, implementar
os adapters, casos de uso, persistência necessária e testes de integração/contrato.

O contrato menciona margem de 35% e cálculo de parcela Price, mas o código não executa essas
regras. Idade mínima, elegibilidade, consentimento, tratamento de FGTS/multa rescisória e
máquina de estados de contrato também não estão implementados. Validar qualquer regra
regulatória com fontes oficiais e atualizadas antes de transformá-la em requisito do sistema.

## 5. Domínio e persistência existentes

Modelos de domínio atuais incluem `Atendimento`, `AtendimentoId`, `AutorizacaoBanco`,
`Banco`, `BancoId`, `CodigoOtp`, `Cpf`, `DadosCliente`, `Dinheiro`, `Oferta`, `OfertaId`,
`OfertasBanco`, `StatusAutorizacao`, `TipoAutorizacao` e `Usuario`.

`TipoAutorizacao` é sealed e tem variantes `Otp`, `Link`, `WhatsApp`, `Nenhuma` e
`Desconhecido`. Tipos novos vindos do parceiro são preservados como `Desconhecido`, evitando
quebrar o fluxo.

As migrations SQL em `src/main/resources/db/migration` criam:

- **V1:** tabelas `trabalhadores`, `simulacoes_clt` e `propostas_clt`;
- **V2:** tabela `usuarios`.

Apesar de V1 criar tabelas para trabalhador/simulação/proposta, atualmente não existem
modelos, portas, adapters JPA ou casos de uso que implementem esses fluxos. O adapter JPA
ativo é o de usuário (`UsuarioPersistenceAdapter`).

Valores monetários do fluxo implementado usam `BigDecimal` encapsulado em `Dinheiro`/`Oferta`.
Não usar `double` ou `float` para cálculos monetários futuros; especificar escala e
arredondamento no requisito financeiro correspondente.

## 6. Arquitetura e convenções

Pacotes principais:

```text
com.estudo.consignado
├── domain/             # modelos e exceções de domínio, sem dependência de framework
├── application/
│   ├── port/in/        # interfaces de casos de uso
│   ├── port/out/       # dependências externas: Hiperban e repositório de usuário
│   └── service/        # orquestração dos casos de uso implementados
└── infrastructure/
    ├── adapter/in/web/ # controllers HTTP, mapper web e tratamento de erros
    ├── adapter/out/    # integração Hiperban e persistência JPA de usuário
    ├── config/         # segurança, OpenAPI e configuração web
    └── security/       # JWT, UserDetailsService, propriedades e seed local
```

Regra de dependência: `infrastructure → application → domain`. Controllers são adapters de
entrada; dependências externas são acessadas por portas e adapters de saída. As interfaces
OpenAPI são geradas durante o build em `build/generated/openapi`; não editar arquivos
gerados.

Ao acrescentar comportamento:

1. confirmar se o requisito está implementado ou apenas descrito no contrato;
2. colocar a orquestração em caso de uso/serviço de aplicação;
3. manter frameworks e integrações nos adapters, atrás das portas apropriadas;
4. atualizar contrato, migrations e documentação junto com a implementação;
5. criar testes focados de domínio, aplicação e adapter conforme o comportamento;
6. não presumir regras legais ou financeiras sem fonte validada.

## 7. Execução e testes locais

`Dockerfile` usa build multi-stage com Java 21 e executa como usuário não-root. O Compose
local inclui API, PostgreSQL com volume persistente e Microcks:

```bash
make docker-up                 # API na porta 8081, PostgreSQL e Microcks
make docker-up API_HOST_PORT=8082  # escolher outra porta se necessário
make docker-down               # para API e PostgreSQL, mantém o volume
make mock-down                 # para Microcks
```

O mock local fica em `localhost:8585`; a API usa `HIPERBAN_BASE_URL` interno da rede Docker.
Credenciais e segredos padrão do Compose são somente para desenvolvimento local. Não reutilizar
esses valores em ambientes compartilhados ou produção. Para execução fora do Compose, use
`make run-dev` ou configure as variáveis `DB_*`, `JWT_SECRET`, `APP_*` e `HIPERBAN_*`.

O projeto usa Gradle Wrapper. `./gradlew test` executa a suíte; `./gradlew check` inclui
validações do contrato. Testes HTTP da Hiperban são condicionais e requerem chave sandbox
`hb_test_`; para desenvolvimento sem credenciais, preferir o mock Microcks.

## 8. Fontes de verdade no repositório

- Contrato da API da aplicação: `src/main/resources/static/openapi/api-consig-clt-v1.yaml`.
- Contrato da Hiperban: `src/main/resources/openapi/hiperban-clt-v1.1.yaml`.
- Configuração e segurança: `src/main/resources/application*.yml` e
  `infrastructure/config/SecurityConfig.java`.
- Código: `src/main/java/com/estudo/consignado`.
- Banco: `src/main/resources/db/migration`.
- Mock/QA: `qa/mocks` e `qa/bruno/consignado-api`.
- Containerização local: `Dockerfile`, `docker-compose.yml`, `Makefile` e `README.md`.
