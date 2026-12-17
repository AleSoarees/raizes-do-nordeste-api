-- V1: cria as tabelas do DER

CREATE TABLE unidade (
    id           BIGSERIAL PRIMARY KEY,
    nome         VARCHAR(120) NOT NULL,
    regiao       VARCHAR(60)  NOT NULL,
    tipo_cozinha VARCHAR(10)  NOT NULL,
    CONSTRAINT ck_unidade_tipo_cozinha CHECK (tipo_cozinha IN ('COMPLETA', 'REDUZIDA'))
);

CREATE TABLE usuario (
    id         BIGSERIAL PRIMARY KEY,
    nome       VARCHAR(120) NOT NULL,
    email      VARCHAR(160) NOT NULL,
    senha_hash VARCHAR(100) NOT NULL,
    perfil     VARCHAR(10)  NOT NULL,
    unidade_id BIGINT REFERENCES unidade (id),
    CONSTRAINT uq_usuario_email UNIQUE (email),
    CONSTRAINT ck_usuario_perfil CHECK (perfil IN ('CLIENTE', 'ATENDENTE', 'COZINHA', 'GERENTE', 'ADMIN')),
    CONSTRAINT ck_usuario_unidade CHECK (
        (perfil IN ('ATENDENTE', 'COZINHA', 'GERENTE') AND unidade_id IS NOT NULL)
        OR (perfil IN ('CLIENTE', 'ADMIN') AND unidade_id IS NULL)
    )
);

CREATE TABLE consentimento (
    id         BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT      NOT NULL REFERENCES usuario (id),
    finalidade VARCHAR(30) NOT NULL,
    concedido  BOOLEAN     NOT NULL,
    data_hora  TIMESTAMP   NOT NULL
);

CREATE TABLE produto (
    id    BIGSERIAL PRIMARY KEY,
    nome  VARCHAR(120) NOT NULL,
    ativo BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE produto_unidade (
    id         BIGSERIAL PRIMARY KEY,
    unidade_id BIGINT        NOT NULL REFERENCES unidade (id),
    produto_id BIGINT        NOT NULL REFERENCES produto (id),
    preco      NUMERIC(10,2) NOT NULL,
    ativo      BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_produto_unidade UNIQUE (unidade_id, produto_id),
    CONSTRAINT ck_produto_unidade_preco CHECK (preco >= 0)
);

CREATE TABLE estoque (
    id         BIGSERIAL PRIMARY KEY,
    unidade_id BIGINT  NOT NULL REFERENCES unidade (id),
    produto_id BIGINT  NOT NULL REFERENCES produto (id),
    quantidade INTEGER NOT NULL,
    CONSTRAINT uq_estoque UNIQUE (unidade_id, produto_id),
    CONSTRAINT ck_estoque_quantidade CHECK (quantidade >= 0)
);

CREATE TABLE pedido (
    id                  BIGSERIAL PRIMARY KEY,
    canal_pedido        VARCHAR(10)   NOT NULL,
    status              VARCHAR(25)   NOT NULL DEFAULT 'AGUARDANDO_PAGAMENTO',
    unidade_id          BIGINT        NOT NULL REFERENCES unidade (id),
    cliente_id          BIGINT REFERENCES usuario (id),
    identificacao       VARCHAR(60),
    forma_pagamento     VARCHAR(30)   NOT NULL,
    total               NUMERIC(10,2) NOT NULL,
    motivo_cancelamento VARCHAR(255),
    criado_em           TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_pedido_canal CHECK (canal_pedido IN ('APP', 'TOTEM', 'BALCAO', 'PICKUP', 'WEB')),
    CONSTRAINT ck_pedido_status CHECK (status IN ('AGUARDANDO_PAGAMENTO', 'EM_PREPARO', 'PRONTO', 'ENTREGUE', 'CANCELADO')),
    CONSTRAINT ck_pedido_cliente_canal CHECK (canal_pedido NOT IN ('APP', 'WEB') OR cliente_id IS NOT NULL)
);

CREATE TABLE item_pedido (
    id             BIGSERIAL PRIMARY KEY,
    pedido_id      BIGINT        NOT NULL REFERENCES pedido (id),
    produto_id     BIGINT        NOT NULL REFERENCES produto (id),
    quantidade     INTEGER       NOT NULL,
    preco_unitario NUMERIC(10,2) NOT NULL,
    CONSTRAINT ck_item_pedido_quantidade CHECK (quantidade > 0)
);

CREATE TABLE pagamento (
    id                 BIGSERIAL PRIMARY KEY,
    pedido_id          BIGINT        NOT NULL REFERENCES pedido (id),
    chave_idempotencia VARCHAR(100)  NOT NULL,
    valor              NUMERIC(10,2) NOT NULL,
    forma              VARCHAR(30)   NOT NULL,
    status             VARCHAR(10)   NOT NULL,
    resposta_gateway   TEXT,
    criado_em          TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_pagamento_chave UNIQUE (pedido_id, chave_idempotencia),
    CONSTRAINT ck_pagamento_status CHECK (status IN ('APROVADO', 'RECUSADO', 'PENDENTE', 'ESTORNADO'))
);

CREATE TABLE auditoria (
    id          BIGSERIAL PRIMARY KEY,
    usuario_id  BIGINT      NOT NULL REFERENCES usuario (id),
    acao        VARCHAR(20) NOT NULL,
    entidade    VARCHAR(10) NOT NULL,
    entidade_id BIGINT      NOT NULL,
    detalhes    TEXT,
    criado_em   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_auditoria_acao CHECK (acao IN ('CRIACAO_PEDIDO', 'CANCELAMENTO', 'MUDANCA_STATUS', 'ENTRADA_ESTOQUE')),
    CONSTRAINT ck_auditoria_entidade CHECK (entidade IN ('PEDIDO', 'ESTOQUE'))
);
