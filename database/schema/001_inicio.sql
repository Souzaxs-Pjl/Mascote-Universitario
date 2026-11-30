-- Estrutura inicial do banco Mascote Universitario
-- Execute em um banco vazio chamado mascote_universitario.

CREATE TABLE universidade (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    sigla VARCHAR(20),
    cidade VARCHAR(100),
    estado CHAR(2),
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE organizacao_esportiva (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    sigla VARCHAR(30),
    tipo VARCHAR(40) NOT NULL,
    universidade_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT fk_organizacao_universidade
        FOREIGN KEY (universidade_id) REFERENCES universidade (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
