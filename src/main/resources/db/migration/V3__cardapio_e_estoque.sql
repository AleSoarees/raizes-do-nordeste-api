-- V3: produtos, cardápio por unidade e estoque inicial

INSERT INTO produto (nome) VALUES
    ('Tapioca de queijo'),
    ('Cuscuz recheado'),
    ('Bolo de macaxeira'),
    ('Suco de caju'),
    ('Café');

INSERT INTO produto_unidade (unidade_id, produto_id, preco)
SELECT u.id, p.id, d.preco
FROM (VALUES
    ('%Recife',    'Tapioca de queijo', 13.00),
    ('%Recife',    'Cuscuz recheado',   16.00),
    ('%Recife',    'Bolo de macaxeira',  8.00),
    ('%Recife',    'Suco de caju',       9.00),
    ('%Recife',    'Café',               6.00),
    ('%Fortaleza', 'Tapioca de queijo', 12.00),
    ('%Fortaleza', 'Cuscuz recheado',   15.00),
    ('%Fortaleza', 'Suco de caju',       8.00),
    ('%Fortaleza', 'Café',               5.00)
) AS d (unidade, produto, preco)
JOIN unidade u ON u.nome LIKE d.unidade
JOIN produto p ON p.nome = d.produto;

INSERT INTO estoque (unidade_id, produto_id, quantidade)
SELECT unidade_id, produto_id, 50
FROM produto_unidade;