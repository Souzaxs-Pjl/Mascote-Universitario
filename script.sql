-- Mascote Universitario - Script consolidado de banco de dados
-- MySQL 8.0+
-- Este arquivo substitui os scripts numerados em database/schema.
-- Execucao: mysql -u root -p < script.sql

CREATE DATABASE IF NOT EXISTS mascote_universitario
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE mascote_universitario;

-- =========================
-- ESTRUTURA PRINCIPAL
-- =========================

CREATE TABLE IF NOT EXISTS universidade (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    sigla VARCHAR(20),
    cidade VARCHAR(100),
    estado CHAR(2),
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS organizacao_esportiva (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    sigla VARCHAR(30),
    tipo VARCHAR(40) NOT NULL,
    universidade_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT fk_organizacao_universidade
        FOREIGN KEY (universidade_id) REFERENCES universidade (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS equipe (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    sigla VARCHAR(30),
    organizacao_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_equipe_organizacao
        FOREIGN KEY (organizacao_id) REFERENCES organizacao_esportiva (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS modalidade (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(500),
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS equipe_modalidade (
    id BIGINT NOT NULL AUTO_INCREMENT,
    equipe_id BIGINT NOT NULL,
    modalidade_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_equipe_modalidade UNIQUE (equipe_id, modalidade_id),
    CONSTRAINT fk_equipe_modalidade_equipe
        FOREIGN KEY (equipe_id) REFERENCES equipe (id),
    CONSTRAINT fk_equipe_modalidade_modalidade
        FOREIGN KEY (modalidade_id) REFERENCES modalidade (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS competicao (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    edicao VARCHAR(50),
    descricao VARCHAR(500),
    data_inicio DATE,
    data_fim DATE,
    organizacao_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_competicao_organizacao
        FOREIGN KEY (organizacao_id) REFERENCES organizacao_esportiva (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS inscricao (
    id BIGINT NOT NULL AUTO_INCREMENT,
    equipe_id BIGINT NOT NULL,
    competicao_id BIGINT NOT NULL,
    data_inscricao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDENTE',
    PRIMARY KEY (id),
    CONSTRAINT uk_inscricao_equipe_competicao UNIQUE (equipe_id, competicao_id),
    CONSTRAINT fk_inscricao_equipe FOREIGN KEY (equipe_id) REFERENCES equipe (id),
    CONSTRAINT fk_inscricao_competicao FOREIGN KEY (competicao_id) REFERENCES competicao (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS competicao_modalidade (
    id BIGINT NOT NULL AUTO_INCREMENT,
    competicao_id BIGINT NOT NULL,
    modalidade_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_competicao_modalidade UNIQUE (competicao_id, modalidade_id),
    CONSTRAINT fk_competicao_modalidade_competicao
        FOREIGN KEY (competicao_id) REFERENCES competicao (id),
    CONSTRAINT fk_competicao_modalidade_modalidade
        FOREIGN KEY (modalidade_id) REFERENCES modalidade (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS participacao_competicao (
    id BIGINT NOT NULL AUTO_INCREMENT,
    equipe_id BIGINT NOT NULL,
    competicao_modalidade_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_participacao_equipe_modalidade UNIQUE (equipe_id, competicao_modalidade_id),
    CONSTRAINT fk_participacao_equipe FOREIGN KEY (equipe_id) REFERENCES equipe (id),
    CONSTRAINT fk_participacao_competicao_modalidade
        FOREIGN KEY (competicao_modalidade_id) REFERENCES competicao_modalidade (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS atleta (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    apelido VARCHAR(100),
    funcao VARCHAR(100),
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS vinculo_atleta_equipe (
    id BIGINT NOT NULL AUTO_INCREMENT,
    atleta_id BIGINT NOT NULL,
    equipe_id BIGINT NOT NULL,
    data_inicio DATE NOT NULL,
    data_fim DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'ATIVO',
    PRIMARY KEY (id),
    CONSTRAINT fk_vinculo_atleta FOREIGN KEY (atleta_id) REFERENCES atleta (id),
    CONSTRAINT fk_vinculo_equipe FOREIGN KEY (equipe_id) REFERENCES equipe (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS partida (
    id BIGINT NOT NULL AUTO_INCREMENT,
    participacao_mandante_id BIGINT NOT NULL,
    participacao_visitante_id BIGINT NOT NULL,
    data_hora DATETIME,
    local VARCHAR(150),
    status VARCHAR(20) NOT NULL DEFAULT 'AGENDADA',
    placar_mandante INT,
    placar_visitante INT,
    PRIMARY KEY (id),
    CONSTRAINT ck_partida_participantes_diferentes
        CHECK (participacao_mandante_id <> participacao_visitante_id),
    CONSTRAINT fk_partida_participacao_mandante
        FOREIGN KEY (participacao_mandante_id) REFERENCES participacao_competicao (id),
    CONSTRAINT fk_partida_participacao_visitante
        FOREIGN KEY (participacao_visitante_id) REFERENCES participacao_competicao (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS regra_pontuacao (
    id BIGINT NOT NULL AUTO_INCREMENT,
    competicao_modalidade_id BIGINT NOT NULL,
    tipo_calculo VARCHAR(20) NOT NULL DEFAULT 'PLACAR',
    pontos_vitoria INT NOT NULL DEFAULT 3,
    pontos_empate INT NOT NULL DEFAULT 1,
    pontos_derrota INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_regra_pontuacao_competicao_modalidade UNIQUE (competicao_modalidade_id),
    CONSTRAINT ck_regra_pontuacao_tipo CHECK (tipo_calculo IN ('PLACAR', 'SETS')),
    CONSTRAINT ck_regra_pontuacao_valores CHECK (
        pontos_vitoria >= 0 AND pontos_empate >= 0 AND pontos_derrota >= 0
    ),
    CONSTRAINT fk_regra_pontuacao_competicao_modalidade
        FOREIGN KEY (competicao_modalidade_id) REFERENCES competicao_modalidade (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS regra_pontuacao_sets (
    id BIGINT NOT NULL AUTO_INCREMENT,
    regra_pontuacao_id BIGINT NOT NULL,
    sets_mandante INT NOT NULL,
    sets_visitante INT NOT NULL,
    pontos_mandante INT NOT NULL,
    pontos_visitante INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_regra_pontuacao_sets_resultado
        UNIQUE (regra_pontuacao_id, sets_mandante, sets_visitante),
    CONSTRAINT ck_regra_pontuacao_sets_resultado CHECK (
        sets_mandante >= 0 AND sets_visitante >= 0 AND sets_mandante <> sets_visitante
    ),
    CONSTRAINT ck_regra_pontuacao_sets_pontos
        CHECK (pontos_mandante >= 0 AND pontos_visitante >= 0),
    CONSTRAINT fk_regra_pontuacao_sets_regra
        FOREIGN KEY (regra_pontuacao_id) REFERENCES regra_pontuacao (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS partida_set (
    id BIGINT NOT NULL AUTO_INCREMENT,
    partida_id BIGINT NOT NULL,
    numero_set INT NOT NULL,
    pontos_mandante INT NOT NULL,
    pontos_visitante INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_partida_set_numero UNIQUE (partida_id, numero_set),
    CONSTRAINT ck_partida_set_numero CHECK (numero_set >= 1),
    CONSTRAINT ck_partida_set_placar CHECK (pontos_mandante >= 0 AND pontos_visitante >= 0),
    CONSTRAINT fk_partida_set_partida FOREIGN KEY (partida_id) REFERENCES partida (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS criterio_desempate (
    id BIGINT NOT NULL AUTO_INCREMENT,
    regra_pontuacao_id BIGINT NOT NULL,
    ordem INT NOT NULL,
    codigo VARCHAR(40) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_criterio_desempate_ordem UNIQUE (regra_pontuacao_id, ordem),
    CONSTRAINT uk_criterio_desempate_codigo UNIQUE (regra_pontuacao_id, codigo),
    CONSTRAINT ck_criterio_desempate_ordem CHECK (ordem >= 1),
    CONSTRAINT fk_criterio_desempate_regra
        FOREIGN KEY (regra_pontuacao_id) REFERENCES regra_pontuacao (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =========================
-- DADOS DE EXEMPLO (IDEMPOTENTES)
-- =========================
-- Instituicoes reais; organizacoes/equipes de exemplo para demonstracao local.
INSERT IGNORE INTO universidade (id, nome, sigla, cidade, estado) VALUES
(1, 'Instituto Federal de Sao Paulo - Campus Sao Carlos', 'IFSP', 'Sao Carlos', 'SP'),
(2, 'Universidade Federal de Sao Carlos', 'UFSCar', 'Sao Carlos', 'SP'),
(3, 'Universidade de Sao Paulo - Campus Sao Carlos', 'USP', 'Sao Carlos', 'SP');

INSERT IGNORE INTO organizacao_esportiva (id, nome, sigla, tipo, universidade_id) VALUES
(1, 'Organizacao Esportiva IFSP Sao Carlos (exemplo)', 'IFSP-ESP', 'ATLÉTICA', 1),
(2, 'Organizacao Esportiva UFSCar (exemplo)', 'UFSCAR-ESP', 'ATLÉTICA', 2),
(3, 'Organizacao Esportiva USP Sao Carlos (exemplo)', 'USP-ESP', 'ATLÉTICA', 3);

INSERT IGNORE INTO equipe (id, nome, sigla, organizacao_id) VALUES
(1, 'Equipe IFSP Sao Carlos (exemplo)', 'IFSP-SC', 1),
(2, 'Equipe UFSCar (exemplo)', 'UFSCar', 2),
(3, 'Equipe USP Sao Carlos (exemplo)', 'USP-SC', 3);

INSERT IGNORE INTO modalidade (id, nome, descricao) VALUES
(1, 'Futsal', 'Modalidade coletiva de futebol em quadra'),
(2, 'Voleibol', 'Modalidade coletiva disputada em sets'),
(3, 'Xadrez', 'Modalidade de estrategia e raciocinio');

INSERT IGNORE INTO equipe_modalidade (id, equipe_id, modalidade_id) VALUES
(1, 1, 1), (2, 2, 1), (3, 3, 1),
(4, 1, 2), (5, 2, 2), (6, 3, 2);

INSERT IGNORE INTO competicao (id, nome, edicao, descricao, data_inicio, data_fim, organizacao_id)
VALUES (1, 'Copa Universitaria de Exemplo', '2027', 'Competicao demonstrativa para testar a API.', '2027-03-01', '2027-11-30', 1);

INSERT IGNORE INTO inscricao (id, equipe_id, competicao_id, status) VALUES
(1, 1, 1, 'APROVADA'), (2, 2, 1, 'APROVADA'), (3, 3, 1, 'APROVADA');

INSERT IGNORE INTO competicao_modalidade (id, competicao_id, modalidade_id) VALUES
(1, 1, 1), (2, 1, 2);

INSERT IGNORE INTO participacao_competicao (id, equipe_id, competicao_modalidade_id) VALUES
(1, 1, 1), (2, 2, 1), (3, 3, 1),
(4, 1, 2), (5, 2, 2), (6, 3, 2);

INSERT IGNORE INTO regra_pontuacao (id, competicao_modalidade_id, tipo_calculo, pontos_vitoria, pontos_empate, pontos_derrota)
VALUES (1, 1, 'PLACAR', 3, 1, 0), (2, 2, 'SETS', 2, 0, 0);

INSERT IGNORE INTO regra_pontuacao_sets (id, regra_pontuacao_id, sets_mandante, sets_visitante, pontos_mandante, pontos_visitante)
VALUES (1, 2, 2, 0, 2, 0), (2, 2, 2, 1, 2, 1), (3, 2, 1, 2, 1, 2), (4, 2, 0, 2, 0, 2);

INSERT IGNORE INTO partida (id, participacao_mandante_id, participacao_visitante_id, data_hora, local, status, placar_mandante, placar_visitante)
VALUES
(1, 1, 2, '2027-04-01 19:00:00', 'Quadra demonstrativa', 'FINALIZADA', 2, 1),
(2, 2, 3, '2027-04-08 19:00:00', 'Quadra demonstrativa', 'AGENDADA', NULL, NULL);

INSERT IGNORE INTO atleta (id, nome, apelido, funcao) VALUES
(1, 'Atleta Exemplo Um', 'Exemplo 1', 'Pivo'),
(2, 'Atleta Exemplo Dois', 'Exemplo 2', 'Goleiro');

INSERT IGNORE INTO vinculo_atleta_equipe (id, atleta_id, equipe_id, data_inicio, status) VALUES
(1, 1, 1, '2027-01-01', 'ATIVO'),
(2, 2, 2, '2027-01-01', 'ATIVO');

-- Para dados oficiais, substitua/remova os registros explicitamente identificados como exemplo.
