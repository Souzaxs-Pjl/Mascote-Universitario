# Documentação da API — Mascote Universitário

Base local: http://localhost:8080. A API acadêmica não implementa autenticação; todas as rotas listadas podem ser chamadas sem cabeçalho Authorization. Utilize apenas em ambiente local ou de demonstração controlado.

## Universidades — /api/universidades
- GET /api/universidades
- GET /api/universidades/{id}
- GET /api/universidades/buscar?nome=ifsp
- POST /api/universidades
- PUT /api/universidades/{id}
- DELETE /api/universidades/{id}
Exemplo JSON: {"nome":"Universidade Exemplo","sigla":"UE","cidade":"São Carlos","estado":"SP"}

## Modalidades — /api/modalidades
- GET /api/modalidades
- GET /api/modalidades/{id}
- POST /api/modalidades
- PUT /api/modalidades/{id}
- DELETE /api/modalidades/{id}
Exemplo JSON: {"nome":"Futsal","descricao":"Modalidade coletiva em quadra"}

## Competições — /api/competicoes
- GET /api/competicoes
- GET /api/competicoes/{id}
- POST /api/competicoes
- PUT /api/competicoes/{id}
- DELETE /api/competicoes/{id}
- GET /api/competicoes/organizacao/{organizacaoId}
- GET /api/competicoes/buscar?nome=copa
- GET /api/competicoes/periodo?inicio=2027-01-01&fim=2027-12-31
Exemplo JSON: {"nome":"Copa Universitária","edicao":"2027","dataInicio":"2027-03-01","dataFim":"2027-11-30","organizacaoId":1}

## Partidas e pontuação
- GET /api/partidas
- GET /api/partidas/{id}
- GET /api/partidas/competicao-modalidade/{id}
- GET /api/partidas/classificacao/{id}
- POST /api/partidas
- PUT /api/partidas/{id}
- PUT /api/partidas/{id}/resultado
- DELETE /api/partidas/{id} (somente agendada; finalizada retorna 409)
- GET /api/regras-pontuacao/{competicaoModalidadeId}
- PUT /api/regras-pontuacao/{competicaoModalidadeId}

## Consultas personalizadas
1. JPQL UniversidadeRepository.buscarPorNome: pesquisa parcial case-insensitive.
2. JPQL CompeticaoRepository.buscarPorOrganizacao: consulta competição pelo relacionamento com organização.
3. JPQL CompeticaoRepository.buscarPorPeriodo: filtra data de início no intervalo.
4. Método derivado CompeticaoRepository.findByNomeContainingIgnoreCase.

## Regras de negócio
- Nome de universidade e modalidade não pode duplicar.
- Competição exige organização esportiva existente.
- Data final não pode preceder data inicial.
- Exclusão de entidade com dados dependentes retorna 409.
- Partida deve usar participantes válidos e diferentes; exclusão só se AGENDADA.
- Classificação é calculada a partir de partidas finalizadas e regra de pontuação.

## Respostas HTTP
200 consulta/atualização; 201 criação; 204 exclusão; 400 dados inválidos; 404 não encontrado; 409 conflito.

Configuração, banco e execução: README.md. DER: docs/DER.md. Coleção HTTP: postman/Mascote-Universitario.postman_collection.json.
