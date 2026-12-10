-- V1: schema inicial do PDV da copiadora
-- Os nomes de tabelas e colunas devem bater com as anotações das entidades JPA,
-- porque o Hibernate roda com ddl-auto=validate.
-- ORDEM IMPORTA: uma tabela só pode referenciar (FK) outra que já existe.

-- ---------------------------------------------------------------------
-- Produto (catálogo: produtos físicos e serviços)
-- ---------------------------------------------------------------------
CREATE TABLE tb_produto (
                            id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            nome               VARCHAR(120)  NOT NULL,
                            categoria          VARCHAR(60),
                            preco              NUMERIC(12,2) NOT NULL,
                            ativo              BOOLEAN       NOT NULL DEFAULT TRUE,
                            controla_estoque   BOOLEAN       NOT NULL,
                            quantidade_estoque INTEGER       NOT NULL DEFAULT 0,

                            CONSTRAINT ck_produto_preco   CHECK (preco >= 0),
                            CONSTRAINT ck_produto_estoque CHECK (quantidade_estoque >= 0)
);

-- ---------------------------------------------------------------------
-- Venda (cabeçalho da venda)
-- data_hora em TIMESTAMPTZ: guarda o instante exato (o fuso entra só no relatório)
-- ---------------------------------------------------------------------
CREATE TABLE tb_venda (
                          id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          data_hora       TIMESTAMPTZ   NOT NULL,
                          forma_pagamento VARCHAR(20)   NOT NULL,
                          valor_total     NUMERIC(12,2) NOT NULL,
                          status          VARCHAR(20)   NOT NULL,

                          CONSTRAINT ck_venda_forma_pagamento
                              CHECK (forma_pagamento IN ('DINHEIRO', 'PIX', 'CARTAO_DEBITO', 'CARTAO_CREDITO')),
                          CONSTRAINT ck_venda_status
                              CHECK (status IN ('CONCLUIDA', 'CANCELADA')),
                          CONSTRAINT ck_venda_valor_total
                              CHECK (valor_total >= 0)
);

-- ---------------------------------------------------------------------
-- Item da venda (linhas da venda, com o preço congelado no momento da venda)
-- Vem por último porque referencia tb_venda e tb_produto
-- ---------------------------------------------------------------------
CREATE TABLE tb_item_venda (
                               id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                               venda_id       BIGINT        NOT NULL,
                               produto_id     BIGINT        NOT NULL,
                               quantidade     INTEGER       NOT NULL,
                               preco_unitario NUMERIC(12,2) NOT NULL,
                               subtotal       NUMERIC(12,2) NOT NULL,

                               CONSTRAINT fk_item_venda_venda   FOREIGN KEY (venda_id)   REFERENCES tb_venda (id),
                               CONSTRAINT fk_item_venda_produto FOREIGN KEY (produto_id) REFERENCES tb_produto (id),
                               CONSTRAINT ck_item_venda_quantidade     CHECK (quantidade > 0),
                               CONSTRAINT ck_item_venda_preco_unitario CHECK (preco_unitario >= 0),
                               CONSTRAINT ck_item_venda_subtotal       CHECK (subtotal >= 0)
);

-- ---------------------------------------------------------------------
-- Índices
-- O PostgreSQL NÃO cria índice automaticamente para chave estrangeira.
-- ---------------------------------------------------------------------

-- Relatório diário: vendas de um intervalo de tempo
CREATE INDEX idx_venda_data_hora ON tb_venda (data_hora);

-- Carregar os itens de uma venda
CREATE INDEX idx_item_venda_venda_id ON tb_item_venda (venda_id);

-- Relatório de produtos mais vendidos (agrupa por produto)
CREATE INDEX idx_item_venda_produto_id ON tb_item_venda (produto_id);