-- Tabela de clientes / trabalhadores (Consentimento LGPD e CTPS)
CREATE TABLE trabalhadores (
    id UUID PRIMARY KEY,
    cpf VARCHAR(11) NOT NULL UNIQUE,
    nome VARCHAR(150) NOT NULL,
    telefone VARCHAR(20),
    email VARCHAR(150),
    consentimento_ativo BOOLEAN NOT NULL DEFAULT FALSE,
    consentimento_expira_em TIMESTAMP WITH TIME ZONE,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tabela de simulações realizadas nos bancos parceiros (ex: via Hiperban)
CREATE TABLE simulacoes_clt (
    id UUID PRIMARY KEY,
    trabalhador_id UUID NOT NULL REFERENCES trabalhadores(id),
    id_externo VARCHAR(100), -- ID retornado pelo agregador/banco
    banco_codigo VARCHAR(10) NOT NULL,
    banco_nome VARCHAR(100) NOT NULL,
    valor_solicitado NUMERIC(15, 2) NOT NULL,
    valor_parcela NUMERIC(15, 2) NOT NULL,
    prazo INTEGER NOT NULL,
    taxa_juros_mensal NUMERIC(6, 4) NOT NULL,
    cet_anual NUMERIC(6, 4),
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tabela de propostas efetivadas (Controle de idempotência e status de webhook)
CREATE TABLE propostas_clt (
    id UUID PRIMARY KEY,
    correlation_id UUID NOT NULL UNIQUE, -- Chave de idempotência
    simulacao_id UUID NOT NULL REFERENCES simulacoes_clt(id),
    proposta_externa_id VARCHAR(100),
    status VARCHAR(40) NOT NULL, -- Ex: PENDENTE_FORMALIZACAO, EM_ANALISE, AVERBADA, RECUSADA
    url_formalizacao TEXT,
    motivo_recusa TEXT,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_trabalhadores_cpf ON trabalhadores(cpf);
CREATE INDEX idx_propostas_externa_id ON propostas_clt(proposta_externa_id);
CREATE INDEX idx_propostas_status ON propostas_clt(status);
