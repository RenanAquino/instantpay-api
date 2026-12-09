# InstantPay API

API REST desenvolvida em Java com Spring Boot para simular operações de pagamento inspiradas no Pix. O projeto foi construído como um monólito modular, com foco em regras de negócio, segurança, consistência de dados e controle de concorrência.

O objetivo é aplicar conceitos de desenvolvimento backend em um cenário que envolve gerenciamento de carteiras, transferências entre usuários e registro de movimentações financeiras.

## Tecnologias

- Java 17
- Spring Boot 4.1.1
- Spring Data JPA
- Spring Security
- JWT (Auth0 Java JWT)
- MySQL 8.4
- Flyway
- Maven
- Docker Compose

## Funcionalidades

- Cadastro, consulta, atualização e encerramento de contas.
- Autenticação de usuários utilizando JWT.
- Criação automática de carteira para novos usuários.
- Consulta de saldo da carteira.
- Transferências entre carteiras utilizando o e-mail do destinatário como chave Pix.
- Controle de idempotência para evitar processamento duplicado de transferências.
- Bloqueio pessimista de carteiras durante transferências para reduzir problemas de concorrência.
- Controle transacional das operações financeiras.
- Registro de débitos e créditos em um ledger.
- Consulta de transferências e histórico de movimentações.
- Tratamento de exceções com respostas HTTP específicas.

## Organização do projeto

O projeto segue uma arquitetura de monólito modular, separando as responsabilidades por domínio.

```text
com.instantpay.app
├── auth
├── user
├── wallet
├── transfer
├── ledger
└── shared
```

Cada módulo concentra suas próprias responsabilidades, como controllers, services, repositories, models, DTOs e exceções.

## Como executar

### Pré-requisitos

- Java 17
- Docker e Docker Compose
- Maven (opcional, pois o projeto inclui Maven Wrapper)

### 1. Clonar o repositório

```bash
git clone https://github.com/RenanAquino/instantpay-api.git
cd instantpay-api
```

### 2. Iniciar o MySQL

O projeto possui um arquivo `compose.yaml` para iniciar uma instância do MySQL 8.4.

```bash
docker compose up -d
```

Configurações do banco utilizadas pelo Compose:

| Configuração | Valor |
|---|---|
| Banco de dados | `instantpay` |
| Usuário | `instantpay` |
| Senha | `instantpay` |
| Porta | `3306` |
| Root password | `root` |

Essas credenciais são destinadas ao ambiente local de desenvolvimento.

### 3. Configurar a aplicação

Configure a conexão com o MySQL nas propriedades da aplicação:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/instantpay
spring.datasource.username=instantpay
spring.datasource.password=instantpay
```

Configure também o segredo utilizado na geração e validação dos tokens JWT, conforme a configuração esperada pelo `TokenService`.

As migrations do banco são gerenciadas pelo Flyway.

### 4. Executar a aplicação

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Windows:

```bash
mvnw.cmd spring-boot:run
```

Por padrão, a API fica disponível em:

```text
http://localhost:8080
```

## Endpoints

As rotas protegidas exigem autenticação e devem receber o token JWT no cabeçalho:

```http
Authorization: Bearer SEU_TOKEN
```

### Autenticação

| Método | Rota | Descrição | Autenticação |
|---|---|---|---|
| POST | `/api/auth/login` | Realiza login e retorna um token JWT | Não |

### Usuários

| Método | Rota | Descrição | Autenticação |
|---|---|---|---|
| POST | `/api/users` | Cadastra um usuário | Não |
| GET | `/api/users` | Consulta o usuário autenticado | Sim |
| PUT | `/api/users` | Atualiza os dados do usuário | Sim |
| PATCH | `/api/users/close` | Encerra a conta do usuário | Sim |

### Carteiras

| Método | Rota | Descrição | Autenticação |
|---|---|---|---|
| GET | `/api/wallets` | Consulta a carteira do usuário autenticado | Sim |

### Transferências

| Método | Rota | Descrição | Autenticação |
|---|---|---|---|
| POST | `/api/transfers` | Realiza uma transferência | Sim |
| GET | `/api/transfers` | Lista as transferências do usuário | Sim |
| GET | `/api/transfers/{transferId}` | Consulta uma transferência específica | Sim |

### Ledger

| Método | Rota | Descrição | Autenticação |
|---|---|---|---|
| GET | `/api/ledger-entries` | Consulta as movimentações da carteira | Sim |

## Exemplos de utilização

Os exemplos abaixo utilizam `curl`.

### Criar usuário

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "João",
    "email": "joao@email.com",
    "password": "senha123"
  }'
```

### Realizar login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "joao@email.com",
    "password": "senha123"
  }'
```

A resposta contém o token JWT, que deverá ser utilizado nas próximas requisições.

### Realizar transferência

```bash
curl -X POST http://localhost:8080/api/transfers \
  -H "Authorization: Bearer SEU_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "idempotencyKey": "550e8400-e29b-41d4-a716-446655440000",
    "receiverEmail": "destinatario@email.com",
    "amount": 10.00
  }'
```

A chave de idempotência deve ser um UUID único para cada operação. Reutilizar uma chave já processada impede a criação de uma transferência duplicada.

## Regras de negócio

- Cada usuário possui uma carteira.
- O e-mail do usuário é utilizado como chave para recebimento de transferências.
- Não são permitidas transferências para a própria carteira.
- O valor da transferência deve ser maior que zero.
- O remetente precisa possuir saldo suficiente.
- Cada transferência possui uma chave de idempotência única.
- As operações de transferência são executadas dentro de uma transação.
- As carteiras são bloqueadas durante a execução da transferência, seguindo uma ordem de aquisição dos bloqueios para reduzir o risco de deadlocks.
- Cada transferência concluída gera dois lançamentos no ledger: um débito na carteira de origem e um crédito na carteira de destino.

## Testes

Para executar os testes automatizados:

```bash
./mvnw test
```

Além dos testes automatizados, os principais fluxos da API foram verificados utilizando requisições HTTP com `curl`, incluindo:

- Cadastro e autenticação de usuários.
- Consulta de usuários e carteiras.
- Transferência com saldo suficiente.
- Tentativa de transferência sem saldo suficiente.
- Consulta de transferências.
- Consulta dos lançamentos no ledger.
- Atualização e encerramento de contas.

## Observações

O InstantPay é um projeto de estudo e portfólio. Ele simula operações de pagamento e não realiza transações financeiras reais.

As credenciais do Docker Compose são destinadas exclusivamente ao desenvolvimento local. Não devem ser utilizadas em ambientes de produção.

## Autor

**Renan Aquino**

- GitHub: [RenanAquino](https://github.com/RenanAquino)
- LinkedIn: [Renan Aquino](https://www.linkedin.com/in/renan-vct-aquino)
- Portfólio: [devrenanaquino.vercel.app](https://devrenanaquino.vercel.app)
