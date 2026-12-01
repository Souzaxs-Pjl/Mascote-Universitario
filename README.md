# Mascote Universitário

API REST para gestão de competições esportivas universitárias: instituições, organizações, equipes, modalidades, inscrições, participações, partidas, resultados e classificação. O projeto é backend-only; a operação e demonstração são feitas por requisições HTTP, sem frontend obrigatório.

## Tecnologias
- Java 21, Spring Boot 3.4.4, Maven
- MySQL 8, Spring Data JPA/Hibernate
- JUnit 5, Mockito; CI executa mvn verify

## Configuração
1. Instale JDK 21, Maven e MySQL 8.
2. Execute o script único na raiz: mysql -u root -p < script.sql
   Ele cria mascote_universitario, todas as tabelas/relacionamentos/restrições e dados demonstrativos. Registros explicitamente marcados como exemplo podem ser removidos ou substituídos por dados oficiais.
3. Configure no PowerShell:
   $env:DB_URL="jdbc:mysql://localhost:3307/mascote_universitario"
   $env:DB_USER="root"
   $env:DB_PASSWORD="SUA_SENHA"
   $env:ADMIN_API_TOKEN="TOKEN_FORTE_LOCAL"
   mvn spring-boot:run
4. Execute os testes: mvn verify

## Segurança
GET é público. POST, PUT, PATCH e DELETE em /api/ exigem Authorization: Bearer SEU_TOKEN. Configure ADMIN_API_TOKEN; se estiver ausente, escrita retorna 503. O token é proteção administrativa para uso acadêmico, não autenticação de usuários finais. Nunca o inclua em frontend, variável pública ou repositório.

## Endpoints
Universidades: GET/POST /api/universidades; GET/PUT/DELETE /api/universidades/{id}.
Modalidades: GET/POST /api/modalidades; GET/PUT/DELETE /api/modalidades/{id}.
Competições: GET/POST /api/competicoes; GET/PUT/DELETE /api/competicoes/{id}; GET /api/competicoes/organizacao/{organizacaoId}; GET /api/competicoes/buscar?nome=copa; GET /api/competicoes/periodo?inicio=2027-01-01&fim=2027-12-31.
Partidas, classificação e pontuação: consulte docs/API.md.

## Entrega
- script.sql: script único do banco e dados de demonstração.
- docs/DER.md: diagrama entidade-relacionamento.
- docs/API.md: endpoints, consultas e regras.
- postman/Mascote-Universitario.postman_collection.json: coleção de requisições.
- Código-fonte completo no repositório.

Projeto acadêmico em desenvolvimento. Antes de uso público, revisar autenticação/autorização, privacidade e testes HTTP de ponta a ponta.