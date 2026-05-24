# Projeto Backend JAVA Spring Boot - SKILL ENVIO DE EMAILS COM THYMELEAF

## Sobre o projeto

Este projeto tem como objetivo implementar a funcionalidade de **envio automático de emails em HTML** usando **Spring Boot + Thymeleaf + SMTP**. A aplicação foi desenvolvida para demonstrar boas práticas em:

- **Notificações transacionais**: emails de boas-vindas, agendas de eventos
- **Templates dinâmicos**: renderização HTML com Thymeleaf
- **Processamento assíncrono**: envio de emails em background com `@Async`
- **Gestão de credenciais**: variáveis de ambiente para dados sensíveis
- **DTOs validados**: validação em tempo de requisição
- **Arquitetura em camadas**: Controller → Service → Repository

Com essa abordagem, buscamos demonstrar integração real com servidor SMTP, organização clara do fluxo de dados e preparação da aplicação para escalabilidade em envios em massa.

---

## Clonar repositório

```bash
git clone https://github.com/igorprnegrao/projeto-skill-Sending-Emails.git
cd MailTestImpl
```

---

## Configuração Inicial

### 1. Clonar o projeto
```bash
git clone https://github.com/igorprnegrao/projeto-skill-Sending-Emails.git
cd MailTestImpl
```

### 2. Criar arquivo `.env` na raiz
```dotenv
MAIL_HOST=sandbox.smtp.mailtrap.io
MAIL_PORT=587
MAIL_USERNAME=seu_username_mailtrap
MAIL_PASSWORD=sua_password_mailtrap
```

### 3. Adicionar variáveis de ambiente no IntelliJ
- `Run > Edit Configurations...`
- Em **Environment variables**, copie as linhas do `.env`
- Clique em `Apply` e `OK`

### 4. Build e execução
```bash
./mvnw clean install
./mvnw spring-boot:run
```

Aplicação estará disponível em: `http://localhost:8080`

---

## Stack Tecnológico

| Componente | Versão |
|-----------|--------|
| Java | 21+ |
| Spring Boot | 4.0.2 |
| Spring Mail | 7.0.3 |
| Thymeleaf | 3.1.3 |
| Hibernate | 7.2.1 |
| H2 Database | 2.4.240 |
| Maven | 3.8+ |

---

## Arquitetura de Camadas

```
Controller (DTOs validadas)
        ↓
Service (Lógica + Orquestração)
        ↓
Mapper / Repository
        ↓
JPA Entity
        ↓
Database
```

---

## Exemplos de Endpoints

### 1. Cadastro de MasterUser (Usuário Principal)

```http
POST /master-users
```

**Body:**
```json
{
  "primeiroNome": "Igor",
  "ultimoNome": "Negrao",
  "email": "igor.teste@mailtrap.io",
  "password": "SenhaForte123",
  "endereco": {
    "contato": "55 (91) 98888-7777",
    "logradouro": "Av. Almirante Barroso",
    "bairro": "Marco",
    "cidade": "Belem",
    "uf": "PA"
  }
}
```

**Response (201 Created):**
```json
{
  "id": "542c0c5b-4084-4822-a9f9-86222b9c8c6b",
  "primeiroNome": "Igor",
  "ultimoNome": "Negrao",
  "email": "igor.teste@mailtrap.io",
  "dataRegistro": "2026-05-23T19:30:00"
}
```

**O que acontece:**
- Valida campos obrigatórios (nome, email, senha, endereço)
- Cria registro no banco H2
- **Envia email de boas-vindas** (HTML via Thymeleaf)
- Retorna dados do usuário criado

---

### 2. Cadastro de Funcionário

```http
POST /master-users/{masterUserId}/funcionario
```

**Body:**
```json
{
  "primeiroNome": "Ana",
  "ultimoNome": "Souza",
  "email": "ana.souza@mailtrap.io",
  "password": "SenhaForte123",
  "endereco": {
    "contato": "55 (91) 98888-7777",
    "logradouro": "Rua das Flores",
    "bairro": "Centro",
    "cidade": "Belem",
    "uf": "PA"
  }
}
```

**Response (201 Created):**
```json
{
  "id": "a7f4d2e1-8b3c-4f2e-9c1a-5d6e7f8a9b0c",
  "primeiroNome": "Ana",
  "ultimoNome": "Souza",
  "email": "ana.souza@mailtrap.io"
}
```

---

### 3. Envio de Agenda (Email em massa com @Async)

```http
POST /master-users/agenda
```

**Body:**
```json
{
  "masterUserId": "542c0c5b-4084-4822-a9f9-86222b9c8c6b",
  "evento": {
    "titulo": "Reuniao de Planejamento Semanal",
    "dataHora": "2026-05-24T09:00:00",
    "local": "Gabinete Central",
    "descricao": "Alinhamento das prioridades da semana"
  },
  "funcionariosIds": []
}
```

**Response (202 Accepted):**
```json
{
  "mensagem": "Agendum enfileirada para disparo assíncrono",
  "evento": "Reuniao de Planejamento Semanal"
}
```

**O que acontece:**
- Busca todos os funcionários do MasterUser (ou apenas `funcionariosIds` se informados)
- Enfileira envio de emails em background (`@Async`)
- Cada email é enviado com delay de 1 minuto (anti rate-limit)
- Resposta retorna **imediatamente** (202 Accepted)

---

## Fluxo de Envio de Email

```
Requisição POST
        ↓
Controller
        ↓
MasterUserController / FuncionarioController
        ↓
RequestDTO (validação @Valid)
        ↓
Service (orquestração de lógica)
        ↓
Repository (persistência)
        ↓
NotificationService/@Async
        ↓
ThymeLeaf (renderiza HTML)
        ↓
Spring Mail (SMTP Mailtrap)
        ↓
Email enviado
        ↓
Inbox Mailtrap / Destinatário
```

---

## Componentes Principais

### EmailService (implementa NotificacaoService)
Responsável por renderizar templates Thymeleaf e enviar emails via SMTP.

```java
@Service
@RequiredArgsConstructor
public class EmailService implements NotificacaoService {

    private final JavaMailSender mailSender;
    private final ThymeleafEngine thymeleafEngine;

    @Override
    public void enviarEmailBoasVindas(MasterUser usuario) {
        // renderiza template EmailBoasVindasThymeLeaf.html
        // substitui variáveis: {{primeiroNome}}, {{dataRegistro}}
        // envia via SMTP
    }

    @Override
    @Async
    public void enviarAgendaPorEmail(Funcionario funcionario, Evento evento) {
        // para cada funcionário, renderiza e envia
        // com delay anti rate-limit
    }
}
```

### NotificationService (@EnableAsync)
Interface que define contrato de notificações.

```java
public interface NotificacaoService {
    void enviarEmailBoasVindas(MasterUser usuario);

    @Async
    void enviarAgendaPorEmail(Funcionario funcionario, Evento evento);
}
```

### Templates Thymeleaf
- `EmailBoasVindasThymeLeaf.html`: email de boas-vindas com dados do usuario
- `EmailAgendaEvento.html`: email de agenda para funcionários

Variáveis substituídas em runtime:
```html
<!-- Boas-vindas -->
<p>Bem-vindo, <span th:text="${usuario.primeiroNome}">Nome</span></p>
<p>Cadastrado em: <span th:text="${usuario.dataRegistro}">Data</span></p>

<!-- Agenda -->
<h2 th:text="${evento.titulo}">Título da Reunião</h2>
<p th:text="${evento.descricao}">Descrição</p>
<p th:text="'Local: ' + ${evento.local}">Local</p>
```

---

## Testes com Postman

### Coleção Postman (Sequência recomendada)

1. **POST /master-users** → cadastrar um usuário (recebe email boas-vindas)
2. **POST /master-users/{id}/funcionario** → cadastrar funcionário (também recebe email)
3. **POST /master-users/agenda** → enviar agenda (múltiplos emails assíncrono)

### Monitorar emails no Mailtrap
- Acesse: https://mailtrap.io/inboxes
- Clique em seu inbox de sandbox
- Visualize emails enviados em tempo real
- Confira se templates foram renderizados corretamente

---

## Tratamento de Erros Comuns

### ❌ `400 Bad Request` - Validação falhou
**Causa**: Faltou campo obrigatório ou violou constraint
**Solução**: Confira os campos: `primeiroNome`, `ultimoNome`, `email`, `password`, `endereco.contato` (padrão: `55 (XX) XXXXX-XXXX`)

### ❌ `422 Unprocessable Entity` - Duplicação de dados
**Causa**: Email ou telefone já cadastrado
**Solução**: Use outro email/telefone de teste

### ❌ SMTP timeout / 535 Authentication Failed
**Causa**: Credenciais Mailtrap incorretas no `.env`
**Solução**: Confirme `MAIL_USERNAME` e `MAIL_PASSWORD` no painel Mailtrap

### ❌ Email não chegando
**Causa**: Mailtrap em sandbox (emails não saem de verdade)
**Solução**: Confira Mailtrap inbox; para produção, mude para servidor SMTP real

---

## Estrutura do Projeto

```
src/
├── main/
│   ├── java/br/com/negraoipr/MailTestImpl/
│   │   ├── MailTestImplApplication.java
│   │   ├── controllers/
│   │   │   ├── MasterUserController.java
│   │   │   ├── FuncionarioController.java
│   │   │   ├── MasterUserRequestDTO.java
│   │   │   ├── FuncionarioRequestDTO.java
│   │   │   └── EnderecoRequestDTO.java
│   │   ├── entities/
│   │   │   ├── MasterUser.java
│   │   │   ├── Funcionario.java
│   │   │   └── Endereco.java
│   │   ├── services/
│   │   │   ├── MasterUserService.java
│   │   │   ├── FuncionarioService.java
│   │   │   ├── EmailService.java
│   │   │   └── NotificacaoService.java
│   │   └── repositories/
│   │       ├── MasterUserRepository.java
│   │       └── FuncionarioRepository.java
│   └── resources/
│       ├── application.yaml
│       └── templates/
│           ├── EmailBoasVindasThymeLeaf.html
│           └── EmailAgendaEvento.html
└── test/
    └── java/...

.env (gitignored)
pom.xml
```

---

## Variáveis de Ambiente (`.env`)

```dotenv
# Mailtrap SMTP Configuration
MAIL_HOST=sandbox.smtp.mailtrap.io
MAIL_PORT=587
MAIL_USERNAME=seu_username_mailtrap
MAIL_PASSWORD=sua_password_mailtrap
```

**Nunca** commit `.env` no Git! Arquivo já está em `.gitignore`.

---

## Deploy para Produção

Para trocar do Mailtrap para servidor SMTP real (produção):

1. Atualize `.env`:
```dotenv
MAIL_HOST=seu-servidor-smtp-real.com
MAIL_PORT=587
MAIL_USERNAME=usuario@seu-dominio.com
MAIL_PASSWORD=senha-verdadeira
```

2. Teste com um email real:
```bash
./mvnw spring-boot:run
# POST /master-users com email@seu-dominio.com
# Email deve chegar na caixa de entrada real
```

---

## Próximas Melhorias

- [ ] Adicionar banco de dados real (PostgreSQL)
- [ ] Implementar fila de mensagens (RabbitMQ / Kafka)
- [ ] Adicionar autenticação OAuth2
- [ ] Testes unitários com JUnit 5 + Mockito
- [ ] Documentação OpenAPI (Swagger)
- [ ] Resgate de emails não entregues (retry logic)
- [ ] Rate limiting por usuário

---

## Autor

**Igor Negrão**

Projeto desenvolvido para fins acadêmicos e prática de desenvolvimento backend com **Java, Spring Boot, Thymeleaf e SMTP**.

---

## Licença

Este projeto é de código aberto e pode ser usado livremente para fins educacionais.

