# Diagrama Entidade-Relacionamento — Mascote Universitário

```mermaid
erDiagram
  UNIVERSIDADE ||--o{ ORGANIZACAO_ESPORTIVA : abriga
  ORGANIZACAO_ESPORTIVA ||--o{ EQUIPE : administra
  ORGANIZACAO_ESPORTIVA ||--o{ COMPETICAO : organiza
  EQUIPE ||--o{ EQUIPE_MODALIDADE : disputa
  MODALIDADE ||--o{ EQUIPE_MODALIDADE : possui
  COMPETICAO ||--o{ INSCRICAO : recebe
  EQUIPE ||--o{ INSCRICAO : solicita
  COMPETICAO ||--o{ COMPETICAO_MODALIDADE : oferece
  MODALIDADE ||--o{ COMPETICAO_MODALIDADE : compoe
  EQUIPE ||--o{ PARTICIPACAO_COMPETICAO : participa
  COMPETICAO_MODALIDADE ||--o{ PARTICIPACAO_COMPETICAO : registra
  ATLETA ||--o{ VINCULO_ATLETA_EQUIPE : possui
  EQUIPE ||--o{ VINCULO_ATLETA_EQUIPE : vincula
  PARTICIPACAO_COMPETICAO ||--o{ PARTIDA : mandante
  PARTICIPACAO_COMPETICAO ||--o{ PARTIDA : visitante
  COMPETICAO_MODALIDADE ||--o| REGRA_PONTUACAO : define
  REGRA_PONTUACAO ||--o{ REGRA_PONTUACAO_SETS : parametriza
  PARTIDA ||--o{ PARTIDA_SET : detalha
  REGRA_PONTUACAO ||--o{ CRITERIO_DESEMPATE : ordena
```

## Entidades e finalidade

- Universidade: instituição de ensino superior.
- OrganizacaoEsportiva: atlética ou organização ligada a uma universidade.
- Equipe: equipe esportiva administrada por uma organização.
- Modalidade: esporte/disciplina esportiva.
- EquipeModalidade: associação equipe-modalidade.
- Competicao: evento organizado por uma organização esportiva.
- Inscricao: pedido de uma equipe para competir.
- CompeticaoModalidade: modalidade oferecida na competição.
- ParticipacaoCompeticao: equipe inscrita em uma modalidade da competição.
- Atleta e VinculoAtletaEquipe: cadastro e histórico de equipe do atleta.
- Partida: confronto entre duas participações na mesma competição-modalidade.
- RegraPontuacao: regra usada para calcular a classificação.
- RegraPontuacaoSets e PartidaSet: regras e placares por sets.
- CriterioDesempate: critérios ordenados para desempate.

Chaves estrangeiras, unicidades e verificações estão declaradas no script.sql.