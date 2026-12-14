# Sistema de Chamados do IFRN

## Sobre o projeto

Esta aplicação é uma API REST para registrar e acompanhar chamados de suporte do IFRN. Ela permite cadastrar setores, categorias e usuários, abrir chamados e controlar seu atendimento até a resolução ou cancelamento.

## Problema que resolve

Solicitações feitas informalmente por WhatsApp, e-mail ou presencialmente não possuem registro, prioridade, responsável ou histórico. Isso dificulta o acompanhamento e a comprovação do que foi realizado.

## Como resolve

A API centraliza os chamados em um banco PostgreSQL. Cada solicitação possui categoria, local, prioridade, status, solicitante e histórico de interações. Técnicos assumem chamados do próprio setor, registram o andamento e encerram o atendimento com uma solução.

O projeto utiliza Java 21, Spring Boot 4, Spring Data JPA, PostgreSQL, Flyway e Docker Compose. As regras de negócio ficam na camada de Service e o banco é criado pelas migrations versionadas. As dependências de MapStruct e Spring Security/JWT estão preparadas para a implementação da versão 2; a autenticação ainda não está ativa.

## Como executar

É necessário ter Docker e Docker Compose instalados. Na raiz do projeto, execute:

```bash
docker compose up --build
```

A API estará disponível em `http://localhost:8080`. O PostgreSQL será iniciado automaticamente e os dados iniciais serão inseridos pelo Flyway.

O Swagger UI fica em `http://localhost:8080/swagger-ui.html` e o documento OpenAPI em `http://localhost:8080/v3/api-docs`.

## Desenvolvimento com recarga automática

Para desenvolver sem reconstruir a imagem a cada alteração, inicie apenas o banco e execute a API localmente:

```bash
docker compose up -d postgres
./mvnw spring-boot:run
```

O Spring Boot DevTools reinicia a aplicação quando as classes no classpath são atualizadas. Após alterar um arquivo Java, use a compilação automática da IDE ou rode `./mvnw compile` em outro terminal. Mudanças em recursos podem ser detectadas ao salvar. Esse fluxo é de desenvolvimento local; `docker compose up --build` continua executando a aplicação empacotada.

Para executar os testes unitários sem subir o banco:

```bash
mvn test
```

As variáveis `POSTGRES_DB`, `POSTGRES_USER` e `POSTGRES_PASSWORD` podem ser usadas para configurar as credenciais do banco. Exemplos completos de requisições estão em [requests.http](requests.http).
