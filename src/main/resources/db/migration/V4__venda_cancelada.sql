-- Momento em que a venda foi cancelada (nulo enquanto a venda não estiver cancelada)
ALTER TABLE tb_venda ADD COLUMN cancelada_em TIMESTAMPTZ;

-- Vendas já canceladas antes desta migration: não sabemos quando foram canceladas.
-- Usamos data_hora como aproximação, para a coluna não ficar nula em venda cancelada.
UPDATE tb_venda SET cancelada_em = data_hora WHERE status = 'CANCELADA';

-- Regra no banco: está cancelada se, e somente se, tem data de cancelamento
ALTER TABLE tb_venda
    ADD CONSTRAINT ck_venda_cancelada_em
        CHECK ((status = 'CANCELADA') = (cancelada_em IS NOT NULL));

CREATE INDEX idx_venda_cancelada_em ON tb_venda (cancelada_em) WHERE cancelada_em IS NOT NULL;