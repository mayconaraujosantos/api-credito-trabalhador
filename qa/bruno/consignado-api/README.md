# Bruno - API Consignado CLT

Collection Bruno dos endpoints atualmente implementados: health check, emissão
de token e fluxo de atendimento/autorização bancária.

## Preparação

1. Abra esta pasta como collection no Bruno.
2. Selecione o ambiente **qa-local**.
3. Configure `username` e `password` com as credenciais do ambiente. Em local,
   elas correspondem a `APP_USERNAME` e `APP_PASSWORD` usados pelo seed de
   desenvolvimento.
4. Aponte `baseUrl` para a aplicação (por padrão `http://localhost:8080`).
5. Para testar sem chamar o parceiro, inicie a API com `make run-mock`. Para
   testar a homologação real, use uma chave `hb_test_` e dados de teste aceitos
   pela Hiperban. Não use dados pessoais reais nem execute o fluxo contra
   produção sem autorização.

As credenciais e o JWT ficam fora da collection versionada: o ambiente contém
valores placeholder para usuário e senha. A chamada **Gerar token** guarda o
JWT em `accessToken` como variável de runtime do Bruno; ele não é gravado no
arquivo do ambiente.

## Sequência recomendada

1. `Health check` — confirma que a API está disponível.
2. `Gerar token` — valida credenciais e armazena o token.
3. `Rejeitar chamada sem token` — verifica o retorno 401 esperado.
4. `Criar atendimento` — cria o atendimento; o script salva automaticamente
   `atendimentoId` e o primeiro `bancoId` retornado.
5. `Iniciar autorização no banco`.
6. `Confirmar autorização com OTP` — substitua `codigoOtp` pelo código do
   ambiente de teste/parceiro.
7. `Consultar ofertas`.

`Token com credenciais inválidas` é um teste negativo independente.

Com `make run-mock`, as operações de atendimento chamam o Microcks local e usam
os exemplos do contrato complementados por `qa/mocks/hiperban-api-examples.yaml`,
sem tráfego para a Hiperban. Fora desse modo, elas chamam a integração configurada
no servidor. Os demais endpoints do contrato OpenAPI ainda não têm controllers
implementados e por isso não estão incluídos aqui.
