# BlueDev – Sistema de Gestão de Ocorrências
**Projeto Integrador (PI) – Fatec | 6º Semestre – 2026**

---

## Sobre o Projeto

O **BlueDev** é um sistema voltado à gestão de ocorrências e alertas corretivos e preventivos em empresas. Seu objetivo é facilitar a comunicação de problemas internos, organizar o acompanhamento das ocorrências e melhorar a rastreabilidade das ações realizadas.

A solução conta com aplicações **Web** e **Mobile** e adota uma arquitetura baseada em **microserviços** desenvolvidos em Java com Spring Boot, utilizando **RabbitMQ** para mensageria assíncrona e notificações em tempo real.

---

## Funcionalidades

- **Registro de Ocorrências:** Cadastro por funcionários via Web ou Mobile.
- **Consulta e Acompanhamento:** Monitoramento de status (pendente, em andamento, resolvida).
- **Gestão de Notificações em Tempo Real:** Alertas nativos no Android (SSE) para usuários administradores quando novas ocorrências são registradas.
- **Administração Centralizada:** Controle por gestores através do Backoffice Web.
- **Gerenciamento de Usuários e Máquinas:** Cadastro, edição e gerenciamento de perfis e equipamentos.
- **Diferenciação de Acesso:** Controle baseado em papéis (Usuário vs. Administrador).

---

##  Arquitetura

O backend é estruturado em microserviços desacoplados, com cada serviço possuindo seu **banco de dados próprio** para garantir autonomia e escalabilidade. O acesso externo é centralizado por um **API Gateway**.

### Tabela de Serviços

| Serviço | Responsabilidade | Porta Externa / Interna |
| :--- | :--- | :--- |
| **API Gateway** | Roteamento centralizado, autenticação e stream de SSE | `8080` |
| **User Service** | Gerenciamento e autenticação de usuários | `8083` |
| **Machine Service** | Gerenciamento de máquinas e equipamentos | `8081` |
| **Occurrence Service**| Registro e acompanhamento de ocorrências | `8082` |
| **Notification Service**| Consumo de eventos e envio de notificações em tempo real (SSE)| `8084` |
| **RabbitMQ** | Broker para mensageria assíncrona de eventos | `5672` / `15672` (Painel Web) |
| **MariaDB** | Instâncias de banco de dados por serviço | `3306` (interno) / `3307` (mapeamento local)|

---

### Comunicação entre os Serviços

1. **Fluxo Principal (HTTP/REST):**
    - As aplicações **Web** e **Mobile** enviam requisições unicamente através do **API Gateway** (`http://localhost:8080`).
    - O **Occurrence Service** faz chamadas síncronas ao **Machine Service** via **OpenFeign** para validação de máquinas.

2. **Fluxo de Mensageria e Notificações (Assíncrono):**
    - **Publicação:** Ao registrar uma ocorrência (`POST /api/ocorrencias`), após o *commit* no banco de dados, o `occurrence-service` publica um evento na Exchange `bluedev.ocorrencias` com a routing key `ocorrencia.registrada`.
    - **Tolerância a Falhas:** Caso o RabbitMQ esteja fora do ar no momento, a ocorrência é gravada no banco normalmente e o erro é logado sem travar a aplicação.
    - **Consumo:** O `notification-service` consome as mensagens da fila `notificacoes.ocorrencia-registrada`. Caso ocorra erro no processamento, a mensagem é movida para a fila Dead Letter Queue (`.dlq`).
    - **Entrega ao Usuário:** O `notification-service` repassa o evento via **SSE** (`/api/notificacoes/stream`) através do Gateway até o dispositivo **Mobile** logado como **ADM**, gerando a notificação local no Android (o criador da ocorrência não recebe a notificação do próprio registro).

---

## Diagrama da Arquitetura

<!-- Coloque a imagem gerada do diagrama aqui (exemplo: ![Diagrama da Arquitetura](./docs/arquitetura.png)) -->
![Diagrama da Arquitetura](docs/diagrama-arquitetura.png)

---

##  Tecnologias Utilizadas

### Backend & Mensageria
- **Java 21** – Linguagem de programação.
- **Spring Boot 4.1.2** – Framework base dos microserviços.
- **Spring Data JPA** – Persistência e acesso aos dados.
- **Spring Cloud Gateway** – Roteamento centralizado.
- **OpenFeign** – Comunicação síncrona declarativa entre microsserviços.
- **RabbitMQ** – Broker de mensagens para eventos assíncronos.
- **Flyway** – Controle de versão das migrations dos bancos de dados.
- **Gradle** – Gerenciamento de dependências e build.
- **Lombok** – Redução de código boilerplate.

### Banco de Dados
- **MariaDB 10.11** – Banco de dados relacional (arquitetura *Database-per-Service*).

### Infraestrutura
- **Docker & Docker Compose** – Conteinerização e orquestração dos serviços.

### Frontend & Mobile
- **Flutter & Dart** – Aplicativo mobile multiplataforma (suporte a SSE e notificações nativas Android).
- **PHP, JavaScript (ES6), HTML5, CSS3** – Implementação do Backoffice Web.

---

## Estrutura do Projeto

```text
PI_FATEC_2026_6_SEMESTRE/
│
├── microservicos/
│   ├── api-gateway/
│   │   ├── Dockerfile
│   │   └── src/
│   ├── user-service/
│   │   ├── Dockerfile
│   │   └── src/
│   ├── machine-service/
│   │   ├── Dockerfile
│   │   └── src/
│   ├── occurrence-service/
│   │   ├── Dockerfile
│   │   └── src/
│   └── notification-service/
│       ├── Dockerfile
│       └── src/
│
├── Bluedev - Web/
│   └── Front-end/
│
├── Bluedev - Mobile/
│   ├── lib/
│   └── pubspec.yaml
│
├── docker-compose.yml
└── README.md
```

---

## Instalação e Execução

### Pré-requisitos
- **Git**
- **Docker Desktop** (com Docker Compose ativado)
- **Flutter SDK** (para execução da aplicação Mobile)

---

### 1. Clonar o Repositório
```bash
git clone https://github.com/seu-usuario/PI_FATEC_2026_6_SEMESTRE.git
cd PI_FATEC_2026_6_SEMESTRE
```

---

### 2. Iniciar os Microserviços e Infraestrutura
Certifique-se de que o Docker esteja em execução e rode na raiz do projeto:

```bash
docker compose up -d --build
```

Este comando efetuará o build e inicialização dos seguintes contêineres:
- Instâncias do MariaDB
- RabbitMQ
- User Service
- Machine Service
- Occurrence Service
- Notification Service
- API Gateway

---

### 3. Verificar o Status dos Serviços
```bash
# Verificar containers em execução
docker compose ps

# Acompanhar os logs globais
docker compose logs -f

# Acompanhar logs de um serviço específico
docker compose logs -f notification-service
```

---

### 4. Endereços Úteis

| Recurso | URL | Descrição / Credenciais |
| :--- | :--- | :--- |
| **API Gateway** | `http://localhost:8080` | Ponto de entrada das APIs |
| **Documentação Swagger** | `http://localhost:8080/swagger-ui.html` | Swagger centralizado no Gateway |
| **Painel do RabbitMQ** | `http://localhost:15672` | Usuário: `bluedev` \| Senha: `bluedev_pass` |
| **Banco de Dados (MariaDB)**| `localhost:3307` | Usuário: `bluedev` \| Senha: `bluedev` |

#### Principais Rotas da API:
- **Usuários:** `http://localhost:8080/api/usuarios/**`
- **Máquinas:** `http://localhost:8080/api/maquinas/**`
- **Ocorrências:** `http://localhost:8080/api/ocorrencias/**`
- **Stream Notificações:** `http://localhost:8080/api/notificacoes/stream`

---

## Testando as Notificações no Mobile

1. **Iniciar a aplicação Flutter:**
   ```bash
   cd "Bluedev - Mobile"
   flutter pub get
   
   # Para execução em Emulador Android:
   flutter run
   
   # Para execução em Celular Físico (substitua o IP):
   flutter run --dart-define=API_BASE_URL=http://IP_DO_COMPUTADOR:8080
   ```
2. Faça login no aplicativo Mobile com uma conta **Administradora (ADM)** e conceda as permissões de notificação do Android.
3. Através do **Backoffice Web** (ou via requisição HTTP), registre uma nova ocorrência utilizando **outro usuário**.
4. O dispositivo Mobile ADM receberá em tempo real a notificação do evento no Android.

#### Teste de retenção de fila (RabbitMQ):
```bash
# Simular Notification Service fora do ar
docker compose stop notification-service

# Registre uma ocorrência. Verifique no painel do RabbitMQ (http://localhost:15672) a mensagem aguardando na fila.

# Reiniciar o serviço e consumir a fila
docker compose start notification-service
```

---

## Limitações Conhecidas

- **Notificações Mobile:** O recebimento em tempo real depende do aplicativo estar aberto ou recém-minimizado (segundo plano). Para recebimento com a aplicação totalmente fechada, será necessária integração com Push Notifications (ex: Firebase Cloud Messaging).
- **Usuários Desconectados:** Se o usuário estiver desconectado durante o disparo, o aviso nativo do Android não será entregue posteriormente; no entanto, o ícone de notificação (*sino*) na tela inicial do app continuará listando os itens não lidos.

---

## Equipe do Projeto

| Frente | Responsáveis | Status |
| :--- | :--- | :--- |
| **Web / Backoffice** | Caio Betegheli, Matheus Guedes | Implementado |
| **Mobile** | Davi Boneli, Melissa Vieira | Implementado |
| **Backend & Microserviços** | Matheus Guedes | Implementado |
