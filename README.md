#   API de Gestão de Eventos


## Índice


- [Sobre](#sobre)
- [Tecnologias Utilizadas](#tecnologias-utilizadas)
- [Arquitetura da API](#arquitetura-da-api)
- [Como a API Funciona](#como-a-api-funciona)
- [Como Rodar o Projeto](#como-rodar-o-projeto)
- [Endpoints](#endpoints)
- [Testes](#testes)
- [Tabelas no Banco de Dados](#tabelas-no-banco-de-dados)


## Sobre


A API de Gestão de Eventos tem como objetivo possibilitar ao usuário a compra de ingressos para eventos. Neste aplicativo, um **evento** é cadastrado por um **organizador** e, em seguida, um **cliente** cadastrado no aplicativo pode comprar um ingresso para um evento que também precisa estar cadastrado na API.

> **Estado atual:** o projeto está em desenvolvimento. Hoje existem apenas os endpoints de cadastro (e o login de cliente). O CRUD completo e o módulo de vendas (`sales`) ainda são planejados. Veja [Endpoints](#endpoints).


## Tecnologias Utilizadas


O projeto foi desenvolvido utilizando as seguintes tecnologias:
- [Java 17](https://docs.oracle.com/en/java/javase/17/)
- [Lombok](https://projectlombok.org/)
- [Spring Boot](https://spring.io/projects/spring-boot)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Spring Security](https://spring.io/projects/spring-security)
- [JWT](https://jwt.io/) 
- [PostgreSQL](https://www.postgresql.org/docs/)
- [Docker](https://docs.docker.com/)
- [Git e Github](https://git-scm.com/doc)

## Arquitetura da API


![dominioGestaoDeEventos](https://github.com/victorgabdev/APIGestaoDeEventos/assets/75862737/fdbc5836-5183-4cc7-84e3-220e89931b73)
## Como a API Funciona

O código é organizado por módulos (`customers`, `events`, `organizers`), cada um com `controllers`, `services`, `repositories` e `entities`. O código transversal fica em `shared` (segurança, validações e tratamento de erros).

Fluxo de uma requisição: **controller** (um por caso de uso) → **service** (método `execute`, com as regras de negócio) → **repository** (Spring Data JPA).

Pontos importantes:
- **Entidades de domínio:** Eventos (`events`), Clientes (`customers`) e Organizadores (`organizers`). A entidade Vendas (`sales`) ainda não foi implementada.
- **Senhas:** a validação de email e a criptografia BCrypt da senha acontecem nos setters de `BaseEntityUser`. As respostas de cadastro nunca devolvem a senha.
- **Autenticação:** JWT (HS256, emissor `EVENTS_APP`). O login retorna `Bearer <token>`, que expira em **1 minuto**. Apenas `POST /customers/`, `POST /customers/login` e `POST /organizers/` são públicos; o restante exige o header `Authorization`.
- **Limitação atual:** ainda não há login de organizador nem distinção de papéis (roles). Qualquer token válido consegue cadastrar eventos, embora a intenção seja que somente organizadores o façam.
- **Erros:** retornam JSON com `message`, `status` e `timestamp`.


## Como Rodar o Projeto

### Pré-requisitos

- JDK 17 ou superior (o projeto compila também com JDK 21), com a variável `JAVA_HOME` configurada
- PostgreSQL rodando em `localhost:5432` (ou Docker, veja abaixo)
- Não é necessário instalar o Maven: use o wrapper (`mvnw`) incluído no projeto

### 1. Clonar o repositório

```bash
git clone https://github.com/victorgabdev/APIGestaoDeEventos.git
cd APIGestaoDeEventos
```

### 2. Subir o banco de dados

A aplicação espera o banco `gestao_eventos` com usuário e senha `admin` / `admin` (configurado em `src/main/resources/application.properties`). Com Docker:

```bash
docker run --name gestao-eventos-db -e POSTGRES_USER=admin -e POSTGRES_PASSWORD=admin -e POSTGRES_DB=gestao_eventos -p 5432:5432 -d postgres
```

As tabelas são criadas e atualizadas automaticamente (`ddl-auto=update`).

### 3. Definir o segredo do JWT

A variável de ambiente `JWT_SECRET` é **obrigatória** (mínimo de 32 caracteres). Sem ela a aplicação não inicia.

PowerShell (Windows):
```powershell
$env:JWT_SECRET = "troque-por-um-segredo-com-pelo-menos-32-caracteres"
```

Bash (Linux/macOS/Git Bash):
```bash
export JWT_SECRET="troque-por-um-segredo-com-pelo-menos-32-caracteres"
```

### 4. Executar a aplicação

```bash
./mvnw spring-boot:run        # Linux/macOS/Git Bash
.\mvnw.cmd spring-boot:run    # PowerShell
```

A API ficará disponível em `http://localhost:8080`.

Para gerar o `.jar`: `./mvnw clean package`.


## Endpoints

| Método | Rota | Autenticação | Descrição |
|---|---|---|---|
| POST | `/customers/` | Não | Cadastra um cliente |
| POST | `/customers/login` | Não | Login do cliente; retorna o token JWT |
| POST | `/organizers/` | Não | Cadastra um organizador |
| POST | `/events/` | Sim (`Authorization: Bearer <token>`) | Cadastra um evento |

### Exemplos

Cadastrar cliente:
```bash
curl -X POST http://localhost:8080/customers/ \
  -H "Content-Type: application/json" \
  -d '{"name":"Maria","email":"maria@email.com","password":"senha123","document":"12345678900","phone":"11999999999"}'
```

Login (retorna `{"token":"Bearer <jwt>"}`):
```bash
curl -X POST http://localhost:8080/customers/login \
  -H "Content-Type: application/json" \
  -d '{"email":"maria@email.com","password":"senha123"}'
```

Cadastrar organizador:
```bash
curl -X POST http://localhost:8080/organizers/ \
  -H "Content-Type: application/json" \
  -d '{"email":"org@email.com","password":"senha123","address":"Rua A, 100","responsible":"João"}'
```

Cadastrar evento (use o `id` do organizador retornado no cadastro como `organizerId`):
```bash
curl -X POST http://localhost:8080/events/ \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <jwt>" \
  -d '{"address":"Arena Central","description":"Show","startAt":"2026-12-20T20:00:00","endAt":"2026-12-20T23:00:00","price":150.00,"quantity":100,"organizerId":"<uuid-do-organizador>"}'
```


## Testes

Os testes unitários (JUnit 5 + Mockito) não precisam de banco de dados:

```bash
./mvnw test -Dtest='!EventosApplicationTests'
```

O `EventosApplicationTests` é um teste de carga de contexto e, por isso, exige o PostgreSQL ativo e o `JWT_SECRET` definido. Para rodar tudo: `./mvnw test`. Para um teste específico: `./mvnw test -Dtest=CreateEventServiceTest`.


## Tabelas no banco de Dados


#### Customers:

<table>
  <tr>
    <th>id</th>
    <th>document</th>
    <th>email</th>
    <th>name</th>
    <th>password</th>
    <th>phone</th>
    <th>created_at</th>
  </tr>
  <tr>
    <td>(PK) uuid</td>
    <td>varchar(255)</td>
    <td>varchar(255)</td>
    <td>varchar(255)</td>
    <td>criptografado </td>
    <td>varchar(255)</td>
    <td>timestamp without zone</td>
  </tr>
</table>

#### Events:

<table>
  <tr>
    <th>id</th>
    <th>address</th>
    <th>available_quantity</th>
    <th>created_at</th>
    <th>description</th>
    <th>end_at</th>
    <th>price</th>
    <th>quantity</th>
    <th>start_at</th>
    <th>organizer_id</th>
  </tr>
  <tr>
    <td>(PK) uuid</td>
    <td>varchar(255)</td>
    <td>integer</td>
    <td>timestamp without zone</td>
    <td>varchar(255)</td>
    <td>timestamp without zone</td>
    <td>numeric(19,2)</td>
    <td>integer</td>
    <td>timestamp without zone</td>
    <td>(FK) uuid</td>
  </tr>
</table>

#### Organizers:

<table>
  <tr>
    <th>id</th>
    <th>address</th>
    <th>Email</th>
    <th>password</th>
    <th>responsible</th>
    <th>created_at</th>
  </tr>
  <tr>
    <td>(PK) uuid</td>
    <td>varchar(255)</td>
    <td>varchar(255)</td>
     <td>varchar(255)</td>
    <td>varchar(255)</td>
    <td>timestamp without zone</td>
  </tr>
</table>
