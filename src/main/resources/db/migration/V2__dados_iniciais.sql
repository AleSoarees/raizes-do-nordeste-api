-- V2: unidades e usuários de teste (senha de todos: Senha@123, gravada com BCrypt)

INSERT INTO unidade (nome, regiao, tipo_cozinha) VALUES
    ('Raízes do Nordeste - Recife', 'Nordeste', 'COMPLETA'),
    ('Raízes do Nordeste - Fortaleza', 'Nordeste', 'REDUZIDA');

INSERT INTO usuario (nome, email, senha_hash, perfil, unidade_id)
SELECT d.nome, d.email, '$2a$10$1g0fUkUlnwb3cnWxXV9Z7euxNmR51y71QlIvzDewcxys9yDIV85eS', d.perfil, u.id
FROM (VALUES
    ('Administrador',       'admin@raizes.com',               'ADMIN',     NULL),
    ('Cliente Teste',       'cliente@raizes.com',             'CLIENTE',   NULL),
    ('Gerente Recife',      'gerente.recife@raizes.com',      'GERENTE',   'Raízes do Nordeste - Recife'),
    ('Atendente Recife',    'atendente.recife@raizes.com',    'ATENDENTE', 'Raízes do Nordeste - Recife'),
    ('Cozinha Recife',      'cozinha.recife@raizes.com',      'COZINHA',   'Raízes do Nordeste - Recife'),
    ('Totem Recife',        'totem.recife@raizes.com',        'ATENDENTE', 'Raízes do Nordeste - Recife'),
    ('Gerente Fortaleza',   'gerente.fortaleza@raizes.com',   'GERENTE',   'Raízes do Nordeste - Fortaleza'),
    ('Atendente Fortaleza', 'atendente.fortaleza@raizes.com', 'ATENDENTE', 'Raízes do Nordeste - Fortaleza'),
    ('Cozinha Fortaleza',   'cozinha.fortaleza@raizes.com',   'COZINHA',   'Raízes do Nordeste - Fortaleza'),
    ('Totem Fortaleza',     'totem.fortaleza@raizes.com',     'ATENDENTE', 'Raízes do Nordeste - Fortaleza')
) AS d (nome, email, perfil, unidade)
LEFT JOIN unidade u ON u.nome = d.unidade;

INSERT INTO consentimento (usuario_id, finalidade, concedido, data_hora)
SELECT id, 'FIDELIDADE', FALSE, CURRENT_TIMESTAMP AT TIME ZONE 'UTC'
FROM usuario WHERE email = 'cliente@raizes.com';