-- V2: categoria do produto passa a ser um enum (CategoriaProduto)
-- A V1 já foi aplicada, então o ajuste vai em uma nova migration (nunca edite uma V já executada).

-- 1. Normaliza dados existentes: o que não for uma categoria válida vira OUTROS
UPDATE tb_produto
SET categoria = 'OUTROS'
WHERE categoria IS NULL
   OR categoria NOT IN ('PERIFERICOS', 'ACESSORIOS', 'PAPELARIA', 'IMPRESSAO',
                        'XEROX', 'ENCADERNACAO', 'OUTROS');

-- 2. Categoria passa a ser obrigatória
ALTER TABLE tb_produto
    ALTER COLUMN categoria SET NOT NULL;

-- 3. O banco só aceita os valores do enum
ALTER TABLE tb_produto
    ADD CONSTRAINT ck_produto_categoria
        CHECK (categoria IN ('PERIFERICOS', 'ACESSORIOS', 'PAPELARIA', 'IMPRESSAO',
                             'XEROX', 'ENCADERNACAO', 'OUTROS'));