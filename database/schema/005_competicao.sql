CREATE TABLE competicao (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    edicao VARCHAR(50),
    descricao VARCHAR(500),
    data_inicio DATE,
    data_fim DATE,
    organizacao_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_competicao_organizacao
        FOREIGN KEY (organizacao_id)
        REFERENCES organizacao_esportiva (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;
