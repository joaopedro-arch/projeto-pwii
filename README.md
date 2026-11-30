# Sistema de Gerenciamento de Eventos — Microsserviços

Projeto acadêmico desenvolvido para a disciplina de Programação para Web II (PW2), utilizando arquitetura de microsserviços com Quarkus, Java e MySQL.

O sistema permite cadastrar e consultar eventos, realizar inscrições de participantes e registrar avaliações, distribuindo essas responsabilidades entre três serviços independentes.

## 1. Arquitetura

O projeto é composto por três microsserviços:

| Microsserviço | Porta | Responsabilidade |
|---|---:|---|
| Event Service | 8080 | Gerenciamento de eventos |
| Registration Service | 8081 | Gerenciamento de inscrições |
| Evaluation Service | 8082 | Registro e consulta de avaliações |

Cada microsserviço possui seu próprio banco de dados lógico e é responsável por sua própria persistência.

### Comunicação entre serviços

- **Registration Service → Event Service:** verifica se o evento existe e está com status `OPEN` antes de permitir uma inscrição.
- **Evaluation Service → Registration Service:** verifica se a inscrição existe, está ativa e corresponde ao evento e participante informados antes de aceitar uma avaliação.

A comunicação entre os serviços ocorre por meio de requisições REST.

### Diagrama da arquitetura

```mermaid
flowchart TD
    A[Cliente HTTP] --> B[Event Service]
    A --> C[Registration Service]
    A --> D[Evaluation Service]

    C -->|Consulta evento| B
    D -->|Valida inscrição| C

    B --> E[(event_db)]
    C --> F[(registration_db)]
    D --> G[(evaluation_db)]

    E --> H[(MySQL 8.4)]
    F --> H
    G --> H
```

## 2. Tecnologias utilizadas

- Java 25
- Quarkus 3.40.1.2
- Maven Wrapper
- MySQL 8.4
- Hibernate ORM com Panache
- Hibernate Validator
- Quarkus REST com Jackson
- MicroProfile REST Client
- SmallRye OpenAPI
- SmallRye Health
- Docker Compose

## 3. Estrutura do projeto

```text
projeto-pwii/
├── docker-compose.yml
├── .env.example
├── .gitignore
├── README.md
│
├── event-service/
│   ├── pom.xml
│   └── src/
│
├── registration-service/
│   ├── pom.xml
│   └── src/
│
└── evaluation-service/
    ├── pom.xml
    └── src/
```

Cada diretório de serviço contém sua própria aplicação Quarkus, configurações, entidades, repositórios e recursos REST.

## 4. Bancos de dados

Os três microsserviços utilizam bancos de dados separados logicamente no mesmo servidor MySQL.

| Serviço | Banco de dados | Usuário |
|---|---|---|
| Event Service | `event_db` | `event_user` |
| Registration Service | `registration_db` | `registration_user` |
| Evaluation Service | `evaluation_db` | `evaluation_user` |

As credenciais são configuradas por variáveis de ambiente, evitando armazenar senhas diretamente nos arquivos versionados.

O Hibernate ORM utiliza a estratégia `update` para atualizar o esquema das tabelas conforme as entidades da aplicação.

## 5. Como executar o projeto

### Pré-requisitos

- Java 25 ou superior.
- Docker e Docker Compose.
- Git.
- Terminal com suporte a comandos Linux.

### 5.1. Clonar o repositório

```bash
git clone https://github.com/joaopedro-arch/projeto-pwii.git
cd projeto-pwii
```

### 5.2. Configurar as variáveis de ambiente

Crie o arquivo `.env` a partir do exemplo:

```bash
cp .env.example .env
```

Configure as seguintes variáveis no arquivo `.env`:

```env
MYSQL_ROOT_PASSWORD=sua_senha_root
EVENT_DB_PASSWORD=sua_senha_event
REGISTRATION_DB_PASSWORD=sua_senha_registration
EVALUATION_DB_PASSWORD=sua_senha_evaluation
```

Utilize senhas próprias e mantenha o arquivo `.env` fora do controle de versão.

### 5.3. Iniciar o MySQL

Na raiz do projeto, execute:

```bash
docker compose up -d
```

Verifique se o contêiner está em execução:

```bash
docker compose ps
```

O Docker Compose cria automaticamente o banco `event_db` e o usuário `event_user`.

Os outros dois bancos e usuários precisam ser criados manualmente.

### 5.4. Criar os bancos e usuários restantes

Acesse o MySQL como administrador:

```bash
docker exec -it mysql-event mysql -uroot -p
```

Informe a senha definida em `MYSQL_ROOT_PASSWORD`.

Execute os comandos SQL abaixo, substituindo os valores de senha pelos mesmos utilizados no arquivo `.env`:

```sql
CREATE DATABASE IF NOT EXISTS registration_db;
CREATE DATABASE IF NOT EXISTS evaluation_db;

CREATE USER IF NOT EXISTS 'registration_user'@'%'
IDENTIFIED BY 'SENHA_REGISTRATION';

CREATE USER IF NOT EXISTS 'evaluation_user'@'%'
IDENTIFIED BY 'SENHA_EVALUATION';

GRANT ALL PRIVILEGES ON registration_db.*
TO 'registration_user'@'%';

GRANT ALL PRIVILEGES ON evaluation_db.*
TO 'evaluation_user'@'%';

FLUSH PRIVILEGES;
```

Para sair do MySQL:

```sql
EXIT;
```

### 5.5. Executar os microsserviços

Cada serviço deve ser iniciado em um terminal separado.

Antes de executar cada aplicação, carregue as variáveis de ambiente:

```bash
cd /workspaces/projeto-pwii
set -a
source .env
set +a
```

**Terminal 1 — Event Service**

```bash
cd /workspaces/projeto-pwii/event-service
./mvnw quarkus:dev
```

**Terminal 2 — Registration Service**

```bash
cd /workspaces/projeto-pwii
set -a
source .env
set +a
cd registration-service
./mvnw quarkus:dev
```

**Terminal 3 — Evaluation Service**

```bash
cd /workspaces/projeto-pwii
set -a
source .env
set +a
cd evaluation-service
./mvnw quarkus:dev
```

Após a inicialização, os serviços estarão disponíveis em:

| Serviço | Endereço |
|---|---|
| Event Service | http://localhost:8080 |
| Registration Service | http://localhost:8081 |
| Evaluation Service | http://localhost:8082 |

## 6. Endpoints da API

### 6.1. Event Service

Responsável pelo gerenciamento dos eventos.

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/events` | Cadastra um evento |
| GET | `/events` | Lista eventos, com possibilidade de filtro por status |
| GET | `/events/{id}` | Consulta um evento pelo ID |
| PUT | `/events/{id}` | Atualiza os dados de um evento |
| PATCH | `/events/{id}/status` | Altera o status de um evento |

### 6.2. Registration Service

Responsável pelas inscrições dos participantes nos eventos.

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/registrations` | Realiza uma inscrição |
| GET | `/registrations/event/{eventId}` | Lista inscrições de um evento |
| GET | `/registrations/participant/{participantId}` | Lista inscrições de um participante |
| DELETE | `/registrations/{id}` | Cancela uma inscrição |

**Endpoint auxiliar de integração:**

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/registrations/{id}` | Consulta uma inscrição pelo ID |

O endpoint auxiliar é utilizado pelo Evaluation Service para validar a inscrição antes de registrar uma avaliação.

O cancelamento de inscrições é realizado por alteração de status, sem exclusão física do registro.

### 6.3. Evaluation Service

Responsável pelo registro e consulta das avaliações dos eventos.

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/evaluations` | Registra uma avaliação |
| GET | `/evaluations/event/{eventId}` | Lista avaliações de um evento |

Uma avaliação possui os seguintes dados:

- Identificador da inscrição.
- Identificador do evento.
- Identificador do participante.
- Nota de 1 a 5.
- Comentário de até 1000 caracteres.
- Data de criação.

## 7. Regras de negócio

### Eventos

- Eventos possuem status.
- Somente eventos com status `OPEN` permitem novas inscrições.
- O cancelamento de eventos é realizado pela alteração de status.

### Inscrições

- Uma inscrição depende da existência do evento.
- O evento precisa estar com status `OPEN`.
- O cancelamento altera o status da inscrição para `CANCELLED`.
- Uma inscrição cancelada não pode ser cancelada novamente.

### Avaliações

- Uma avaliação depende de uma inscrição existente.
- A inscrição precisa estar com status `ACTIVE`.
- O evento e o participante informados devem corresponder aos dados da inscrição.
- A nota deve estar entre 1 e 5.
- O comentário possui limite de 1000 caracteres.
- Avaliações não podem ser editadas nesta versão.

## 8. Documentação e saúde dos serviços

Os serviços utilizam SmallRye OpenAPI e SmallRye Health.

Endpoints de referência:

| Recurso | Event Service | Registration Service | Evaluation Service |
|---|---|---|---|
| OpenAPI | `/q/openapi` | `/q/openapi` | `/q/openapi` |
| Health | `/q/health` | `/q/health` | `/q/health` |
| Health Live | `/q/health/live` | `/q/health/live` | `/q/health/live` |
| Health Ready | `/q/health/ready` | `/q/health/ready` | `/q/health/ready` |

Durante o desenvolvimento, a interface Swagger UI pode ser acessada em `/q/swagger-ui`, conforme a configuração do ambiente.

## 9. Validação do funcionamento

O funcionamento dos microsserviços foi verificado por meio de requisições HTTP utilizando `curl`.

Foram verificadas operações como:

- Cadastro e consulta de eventos.
- Criação e consulta de inscrições.
- Cancelamento de inscrições.
- Validação de inscrições canceladas.
- Comunicação entre Registration Service e Event Service.
- Comunicação entre Evaluation Service e Registration Service.
- Registro e consulta de avaliações.
- Tratamento de situações inválidas e indisponibilidade de serviços.

As dependências de testes do Quarkus e Rest Assured estão configuradas nos projetos. A validação funcional descrita acima foi realizada manualmente por requisições HTTP.

## 10. Decisões de escopo e funcionalidades removidas

Para reduzir a complexidade e garantir a conclusão do projeto dentro do prazo, algumas funcionalidades da proposta inicial foram removidas ou simplificadas.

| Funcionalidade original | Decisão | Justificativa |
|---|---|---|
| Excluir eventos | Removida | O cancelamento é realizado pela alteração do status do evento |
| Listar todas as inscrições | Removida | As consultas são direcionadas por evento ou participante |
| Consultar inscrição por ID | Adaptada | Implementada como endpoint auxiliar para integração com o serviço de avaliações |
| Consultar avaliação por ID | Removida | As avaliações são consultadas por evento |
| Atualizar avaliação | Removida | As avaliações não podem ser editadas nesta versão |
| Excluir avaliação | Removida | Não é essencial ao fluxo principal |
| Categorias de eventos | Removidas | Funcionalidade opcional |
| Autenticação JWT | Não implementada | Não é requisito obrigatório do escopo |
| Métricas avançadas | Não implementadas | Fora do escopo mínimo |
| Tolerância avançada a falhas | Não implementada | Fora do escopo mínimo |

### Funcionalidades preservadas

- Três microsserviços independentes.
- Persistência com Hibernate ORM e Panache.
- Bancos de dados separados logicamente.
- Comunicação REST entre microsserviços.
- Validação de dados.
- Tratamento básico de erros.
- Documentação OpenAPI.
- Verificação funcional dos endpoints por requisições HTTP.
- Verificação de saúde dos serviços.

## 11. Considerações finais

O projeto demonstra a aplicação dos conceitos de arquitetura de microsserviços, separação de responsabilidades, persistência independente e comunicação entre aplicações por meio de APIs REST.

A redução do escopo permitiu concentrar a implementação nos principais fluxos de gerenciamento de eventos, inscrições e avaliações, mantendo a independência dos serviços e suas respectivas responsabilidades.