CREATE TABLE regra_pontuacao (
    id BIGINT NOT NULL AUTO_INCREMENT,
    competicao_modalidade_id BIGINT NOT NULL,
    tipo_calculo VARCHAR(20) NOT NULL DEFAULT 'PLACAR',
    pontos_vitoria INT NOT NULL DEFAULT 3,
    pontos_empate INT NOT NULL DEFAULT 1,
    pontos_derrota INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_regra_pontuacao_competicao_modalidade
        UNIQUE (competicao_modalidade_id),
    CONSTRAINT ck_regra_pontuacao_tipo
        CHECK (tipo_calculo IN ('PLACAR', 'SETS')),
    CONSTRAINT ck_regra_pontuacao_valores
        CHECK (
            pontos_vitoria >= 0
            AND pontos_empate >= 0
            AND pontos_derrota >= 0
        ),
    CONSTRAINT fk_regra_pontuacao_competicao_modalidade
        FOREIGN KEY (competicao_modalidade_id)
        REFERENCES competicao_modalidade (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;


CREATE TABLE regra_pontuacao_sets (
    id BIGINT NOT NULL AUTO_INCREMENT,
    regra_pontuacao_id BIGINT NOT NULL,
    sets_mandante INT NOT NULL,
    sets_visitante INT NOT NULL,
    pontos_mandante INT NOT NULL,
    pontos_visitante INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_regra_pontuacao_sets_resultado
        UNIQUE (regra_pontuacao_id, sets_mandante, sets_visitante),
    CONSTRAINT ck_regra_pontuacao_sets_resultado
        CHECK (
            sets_mandante >= 0
            AND sets_visitante >= 0
            AND sets_mandante <> sets_visitante
        ),
    CONSTRAINT ck_regra_pontuacao_sets_pontos
        CHECK (pontos_mandante >= 0 AND pontos_visitante >= 0),
    CONSTRAINT fk_regra_pontuacao_sets_regra
        FOREIGN KEY (regra_pontuacao_id)
        REFERENCES regra_pontuacao (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;


CREATE TABLE partida_set (
    id BIGINT NOT NULL AUTO_INCREMENT,
    partida_id BIGINT NOT NULL,
    numero_set INT NOT NULL,
    pontos_mandante INT NOT NULL,
    pontos_visitante INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_partida_set_numero
        UNIQUE (partida_id, numero_set),
    CONSTRAINT ck_partida_set_numero
        CHECK (numero_set >= 1),
    CONSTRAINT ck_partida_set_placar
        CHECK (pontos_mandante >= 0 AND pontos_visitante >= 0),
    CONSTRAINT fk_partida_set_partida
        FOREIGN KEY (partida_id)
        REFERENCES partida (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;


CREATE TABLE criterio_desempate (
    id BIGINT NOT NULL AUTO_INCREMENT,
    regra_pontuacao_id BIGINT NOT NULL,
    ordem INT NOT NULL,
    codigo VARCHAR(40) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_criterio_desempate_ordem
        UNIQUE (regra_pontuacao_id, ordem),
    CONSTRAINT uk_criterio_desempate_codigo
        UNIQUE (regra_pontuacao_id, codigo),
    CONSTRAINT ck_criterio_desempate_ordem
        CHECK (ordem >= 1),
    CONSTRAINT fk_criterio_desempate_regra
        FOREIGN KEY (regra_pontuacao_id)
        REFERENCES regra_pontuacao (id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;
