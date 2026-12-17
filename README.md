# Sistema de Chamados do IFRN

API REST em Java 21 e Spring Boot 4 para abertura e acompanhamento de chamados. Usa PostgreSQL, Flyway, Spring Data JPA, MapStruct, Spring Security com JWT e Swagger/OpenAPI.

## Executar com Docker

Na raiz do projeto:

```bash
docker compose up --build
```

A API fica em `http://localhost:8080`, o Swagger UI em `http://localhost:8080/swagger-ui.html` e o OpenAPI em `http://localhost:8080/v3/api-docs`. O banco e os usuários de demonstração são criados automaticamente. Para subir novamente, `docker compose up` basta quando a imagem já está construída.

O Compose define `JWT_SECRET` e `JWT_EXPIRATION_SECONDS`. Se `JWT_SECRET` não for informado, o contêiner gera a variável com uma chave aleatória em cada inicialização; tokens anteriores deixam de valer após reiniciar. Para manter tokens válidos entre reinicializações, defina uma chave com pelo menos 32 bytes UTF-8 antes de subir:

```bash
export JWT_SECRET='substitua-por-uma-chave-aleatoria-com-ao-menos-32-bytes'
export JWT_EXPIRATION_SECONDS=3600
docker compose up --build
```

Nenhuma chave JWT é versionada. O valor de expiração padrão é 3600 segundos. As credenciais do PostgreSQL podem ser configuradas com `POSTGRES_DB`, `POSTGRES_USER` e `POSTGRES_PASSWORD`.

## Usuários de demonstração

| Perfil | Email | Senha | Setor |
| --- | --- | --- | --- |
| ADMIN | `admin@ifrn.edu.br` | `Admin@123` | — |
| SOLICITANTE | `ana@ifrn.edu.br` | `Usuario@123` | — |
| SOLICITANTE | `bruno@ifrn.edu.br` | `Usuario@123` | — |
| TECNICO | `carlos@ifrn.edu.br` | `Usuario@123` | COTIC |
| TECNICO | `diana@ifrn.edu.br` | `Usuario@123` | Manutenção |

As senhas do seed são armazenadas como hash BCrypt. São credenciais públicas apenas para a demonstração acadêmica.

## Login e token

O registro público sempre cria um solicitante:

```http
POST /auth/registrar
Content-Type: application/json

{"nome":"Novo Solicitante","email":"novo@ifrn.edu.br","matricula":"2026005","senha":"Senha@123"}
```

Para entrar:

```http
POST /auth/login
Content-Type: application/json

{"email":"ana@ifrn.edu.br","senha":"Usuario@123"}
```

A resposta contém `token` e `tipo: "Bearer"`. Envie `Authorization: Bearer <token>` em cada requisição protegida. O token contém email, perfil e expiração; a API consulta o usuário no banco a cada requisição para respeitar desativação e mudança de perfil. A documentação Swagger permite informar o token no botão **Authorize**. As rotas da documentação são públicas para permitir esse fluxo.

## Endpoints e perfis

| Método e rota | Perfil | Regra adicional |
| --- | --- | --- |
| `POST /auth/registrar`, `POST /auth/login` | Público | Registro sempre SOLICITANTE |
| `GET/POST /setores`, `GET/PUT/PATCH/DELETE /setores/{id}` | ADMIN | PATCH atualiza apenas campos enviados |
| `GET/POST /categorias`, `GET/PUT/DELETE /categorias/{id}` | ADMIN | — |
| `GET /setores/{id}/categorias` | ADMIN | — |
| `GET /usuarios`, `GET /usuarios/{id}` | ADMIN | — |
| `POST /usuarios/tecnicos` | ADMIN | Técnico deve ter setor |
| `PUT /usuarios/tecnicos/{id}` | ADMIN | Apenas técnico |
| `PATCH /usuarios/tecnicos/{id}/desativar` | ADMIN | Bloqueia login e token existente |
| `GET /usuarios/{id}/chamados` | ADMIN | Consulta administrativa |
| `GET /chamados` | ADMIN | Lista global com filtros e paginação |
| `POST /chamados` | SOLICITANTE | Solicitante vem do token |
| `GET /chamados/meus` | SOLICITANTE | Apenas os próprios |
| `GET /chamados/setor` | TECNICO | Apenas setor do técnico |
| `GET /chamados/{id}` | ADMIN, SOLICITANTE, TECNICO | Solicitante só vê o próprio; técnico só vê setor |
| `PATCH /chamados/{id}/assumir` | TECNICO | ABERTO e mesmo setor |
| `POST /chamados/{id}/interacoes` | SOLICITANTE, TECNICO | Solicitante dono ou técnico atribuído |
| `PATCH /chamados/{id}/resolver` | TECNICO | Técnico atribuído, mesmo setor e solução obrigatória |
| `PATCH /chamados/{id}/cancelar` | SOLICITANTE | Dono e chamado ABERTO |

Listagens aceitam `page`, `size` e `sort`. O máximo de `size` é 50. Chamados seguem `ABERTO → EM_ATENDIMENTO → RESOLVIDO`. Como extensão do projeto, o solicitante pode cancelar um chamado ainda ABERTO, resultando em `CANCELADO`.

Sem token, com token inválido ou expirado: `401`. Autenticado sem permissão ou fora do setor/dono: `403`. Erros têm corpo JSON com `timestamp`, `status` e `mensagem`; erros de validação e negócio incluem também `caminho`.

O arquivo [requests.http](requests.http) contém o roteiro de registro → login → abertura → atribuição → interação → resolução e exemplos de acesso negado.

## Desenvolvimento e testes

```bash
docker compose up -d postgres
./mvnw spring-boot:run
```

O DevTools reinicia a aplicação quando as classes são recompiladas. Para verificar os testes unitários:

```bash
./mvnw test
```

O esquema é validado pelo Hibernate e criado por migrations Flyway. O controle otimista de versão impede que duas requisições atribuam ou alterem o mesmo chamado simultaneamente sem conflito.

## Roteiro da entrevista

1. Subir `docker compose up` e conferir as migrations no log.
2. Registrar ou entrar como solicitante e abrir chamado na categoria `2` (COTIC).
3. Entrar como Carlos, listar `/chamados/setor`, assumir, interagir e resolver com solução.
4. Mostrar 401 sem token e 403 com Bruno consultando o chamado de outro solicitante ou Diana tentando assumi-lo.
5. Localizar no código: `SecurityConfig` (JWT e perfis), `ChamadoService` (dono e setor), `UsuarioMapper` e classes geradas em `target/generated-sources/annotations`, migrations e limites `@Transactional`.

Para as perguntas sobre o Projeto Integrador, prepare separadamente os trechos do seu PI que demonstram autenticação, divisão de camadas e sua contribuição pessoal.
