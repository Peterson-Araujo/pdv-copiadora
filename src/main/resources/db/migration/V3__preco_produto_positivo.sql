ALTER TABLE tb_produto DROP CONSTRAINT ck_produto_preco;
ALTER TABLE tb_produto ADD CONSTRAINT ck_produto_preco CHECK (preco > 0);