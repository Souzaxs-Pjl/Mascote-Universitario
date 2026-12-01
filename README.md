# Mascote Universitário

Sistema acadêmico de gestão esportiva universitária, desenvolvido em Java com Spring Boot e MySQL.

## Tecnologias

- Java 21
- Spring Boot 3
- Maven
- MySQL 8
- JUnit e Mockito para testes

## Situação do projeto

O backend está em desenvolvimento incremental. O fluxo de partidas, classificação e configuração de pontuação possui testes automatizados. O GitHub Actions executa `mvn verify` a cada alteração.

**Ainda não considerar pronto para produção:** a proteção atual das operações de escrita usa um token administrativo de servidor. A autenticação administrativa integrada ao frontend ainda precisa ser implementada antes de liberar operações de escrita por uma interface pública.

## Preparar o banco de dados

1. Crie um banco MySQL vazio chamado `mascote_universitario`.
2. Execute os scripts SQL de `database/schema` em ordem numérica, de `001_inicio.sql` até `012_regra_pontuacao.sql`.
3. Não execute novamente os scripts em uma base já migrada: eles criam tabelas e podem falhar se elas já existirem.

A aplicação usa por padrão `jdbc:mysql://localhost:3307/mascote_universitario`. Ajuste a porta se o seu MySQL estiver em outra.

## Configuração por variáveis de ambiente

| Variável | Finalidade | Padrão local |
| --- | --- | --- |
| `PORT` | Porta HTTP da aplicação | `8080` |
| `DB_URL` | URL JDBC do MySQL | `jdbc:mysql://localhost:3307/mascote_universitario` |
| `DB_USER` | Usuário do banco | `root` |
| `DB_PASSWORD` | Senha do banco | vazia |
| `ADMIN_API_TOKEN` | Token que protege operações de escrita | não configurado |

Defina um valor forte e aleatório para `ADMIN_API_TOKEN` no ambiente do servidor. Se ele não estiver configurado, operações de escrita retornam `503 Service Unavailable`. Se o token enviado estiver ausente ou incorreto, retornam `401 Unauthorized`.

Nunca coloque o token administrativo no código frontend, em variáveis públicas como `VITE_*`, no repositório ou em mensagens. Um segredo enviado ao navegador deixa de ser secreto. Para habilitar escrita pela interface, implemente autenticação administrativa real no backend ou um fluxo seguro de sessão antes de conectar o frontend.

### Exemplo no PowerShell (Windows)

```powershell
$env:DB_URL="jdbc:mysql://localhost:3307/mascote_universitario"
$env:DB_USER="root"
$env:DB_PASSWORD="SUA_SENHA_LOCAL"
$env:ADMIN_API_TOKEN="SEU_TOKEN_FORTE"
mvn spring-boot:run
```

### Exemplo no Linux/macOS

```bash
export DB_URL="jdbc:mysql://localhost:3307/mascote_universitario"
export DB_USER="root"
export DB_PASSWORD="SUA_SENHA_LOCAL"
export ADMIN_API_TOKEN="SEU_TOKEN_FORTE"
mvn spring-boot:run
```

## Executar testes

```bash
mvn verify
```

## Endpoints disponíveis

### Partidas

- `GET /api/partidas` — consulta partidas.
- `GET /api/partidas/competicao-modalidade/{id}` — partidas por competição/modalidade.
- `GET /api/partidas/classificacao/{id}` — classificação da competição/modalidade.
- `POST /api/partidas` — cria partida (token administrativo obrigatório).
- `PUT /api/partidas/{id}` — atualiza partida (token administrativo obrigatório).
- `PUT /api/partidas/{id}/resultado` — registra/atualiza resultado (token administrativo obrigatório).

### Regras de pontuação

- `GET /api/regras-pontuacao/{competicaoModalidadeId}` — consulta a regra; se não houver configuração, retorna pontuação padrão 3/1/0.
- `PUT /api/regras-pontuacao/{competicaoModalidadeId}` — cria ou atualiza pontuação por placar (token administrativo obrigatório).

Para operações de escrita, envie o cabeçalho `Authorization: Bearer SEU_TOKEN` a partir de um cliente seguro. O token é uma proteção temporária de servidor, não um sistema de contas administrativas.

## Segurança

- Não versione senhas, tokens ou credenciais.
- Use variáveis de ambiente no servidor.
- Mantenha `spring.jpa.hibernate.ddl-auto=none`: a estrutura é controlada pelos scripts SQL.
- Não exponha operações administrativas a usuários públicos até existir autenticação e autorização apropriadas.
