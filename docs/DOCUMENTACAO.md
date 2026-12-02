# Documentação — Sistema de Biblioteca em Microsserviços

**Disciplina:** APIs e Microsserviços — TADS
**Integrantes:** Gabriel Correa e Fernando Washington
**Estratégia de comunicação:** Opção A — comunicação síncrona com RestClient

---

## 1. Domínio escolhido

**Biblioteca (empréstimo de livros).**

Escolhemos esse domínio porque é conhecido por todos e, mesmo sendo simples, se divide naturalmente em três responsabilidades: **o acervo de livros**, **os empréstimos** e **os avisos aos leitores**. Isso deixa clara a separação em microsserviços e a comunicação entre eles.

## 2. Propósito da aplicação

Em muitas bibliotecas o controle de empréstimos ainda é feito em planilhas ou cadernos: é difícil saber quantos exemplares estão disponíveis, e o leitor não recebe confirmação do prazo de devolução.

A aplicação permite:

- cadastrar os livros e acompanhar quantos exemplares estão na prateleira;
- registrar empréstimos e devoluções, impedindo emprestar um livro sem exemplar disponível;
- atualizar o estoque automaticamente a cada empréstimo e devolução;
- gerar uma notificação para o leitor com o prazo de devolução e com a confirmação da devolução.

## 3. Arquitetura

```mermaid
flowchart LR
    cliente([Cliente<br/>Postman])

    subgraph S2[emprestimo-service :8082]
        emp[API /emprestimos]
        dbe[(H2<br/>emprestimo-db)]
        emp --- dbe
    end

    subgraph S1[catalogo-service :8081]
        cat[API /livros]
        dbc[(H2<br/>catalogo-db)]
        cat --- dbc
    end

    subgraph S3[notificacao-service :8083]
        not[API /notificacoes]
        dbn[(H2<br/>notificacao-db)]
        not --- dbn
    end

    cliente -->|HTTP| emp
    cliente -->|HTTP| cat
    cliente -->|HTTP| not
    emp ==>|"RestClient<br/>POST /livros/{id}/retirada<br/>POST /livros/{id}/devolucao"| cat
    emp ==>|"RestClient<br/>POST /notificacoes"| not
```

**Implantação:** cada microsserviço roda em um contêiner Docker definido no `docker-compose.yml`. Cada um tem **seu próprio banco de dados** (H2 salvo em arquivo, em um volume Docker) — nenhum serviço acessa o banco do outro.

| Componente | Porta | Tecnologia |
|---|---|---|
| catalogo-service | 8081 | Java 17, Spring Boot 3.3, Spring Web, Spring Data JPA, H2 |
| emprestimo-service | 8082 | Java 17, Spring Boot 3.3, Spring Web (RestClient), Spring Data JPA, H2 |
| notificacao-service | 8083 | Java 17, Spring Boot 3.3, Spring Web, Spring Data JPA, H2 |

## 4. Descrição dos microsserviços

### 4.1 catalogo-service (porta 8081)
**Responsabilidade:** manter o acervo de livros e a quantidade de exemplares disponíveis.

| Método | Rota | Descrição |
|---|---|---|
| GET | `/livros` | Lista todos os livros |
| GET | `/livros/{id}` | Busca um livro |
| POST | `/livros` | Cadastra um livro (`titulo`, `autor`, `quantidadeTotal`) |
| PUT | `/livros/{id}` | Atualiza um livro |
| DELETE | `/livros/{id}` | Remove um livro |
| POST | `/livros/{id}/retirada` | Tira 1 exemplar (404 se não existe, 409 se não há exemplar) — usado pelo emprestimo-service |
| POST | `/livros/{id}/devolucao` | Devolve 1 exemplar — usado pelo emprestimo-service |

Ao subir pela primeira vez, cadastra 4 livros de exemplo.

### 4.2 emprestimo-service (porta 8082)
**Responsabilidade:** registrar empréstimos e devoluções.

| Método | Rota | Descrição |
|---|---|---|
| GET | `/emprestimos` | Lista empréstimos (filtro opcional `?status=ATIVO` ou `DEVOLVIDO`) |
| GET | `/emprestimos/{id}` | Busca um empréstimo |
| POST | `/emprestimos` | Registra empréstimo (`livroId`, `nomeLeitor`, `emailLeitor`); prazo de 14 dias |
| PUT | `/emprestimos/{id}/devolucao` | Registra a devolução |

**Regras:** não empresta livro inexistente (404) nem sem exemplar (409); não devolve duas vezes (409); se o catálogo estiver fora do ar, responde 503.
**Clientes RestClient:** `CatalogoClient` (retirada/devolução de exemplar) e `NotificacaoClient` (registro do aviso).

### 4.3 notificacao-service (porta 8083)
**Responsabilidade:** gerar e guardar os avisos enviados aos leitores.

| Método | Rota | Descrição |
|---|---|---|
| GET | `/notificacoes` | Lista todas as notificações (mais novas primeiro) |
| GET | `/notificacoes?email=...` | Notificações de um leitor |
| GET | `/notificacoes/{id}` | Busca uma notificação |
| POST | `/notificacoes` | Cria a notificação (`tipo` EMPRESTIMO ou DEVOLUCAO) — usado pelo emprestimo-service |

## 5. Fluxo de dados

Toda a comunicação entre os serviços é **síncrona**, por HTTP, usando **RestClient**: o emprestimo-service faz a chamada e espera a resposta antes de continuar.

### 5.1 Realizar um empréstimo — `POST /emprestimos`

```mermaid
sequenceDiagram
    actor U as Cliente
    participant E as emprestimo-service
    participant C as catalogo-service
    participant N as notificacao-service

    U->>E: POST /emprestimos {livroId, nomeLeitor, emailLeitor}
    E->>C: POST /livros/{id}/retirada (RestClient)
    alt livro não existe / sem exemplar
        C-->>E: 404 / 409
        E-->>U: 404 / 409
    else disponível
        C-->>E: 200 livro (quantidadeDisponivel - 1)
        E->>E: salva empréstimo (ATIVO)
        E->>N: POST /notificacoes (RestClient)
        N-->>E: 201 notificação salva
        E-->>U: 201 Created
    end
```

1. O emprestimo-service valida os dados (400 se faltar algo).
2. **RestClient → catálogo:** pede para retirar 1 exemplar. O catálogo confere se o livro existe (404) e se há exemplar (409); se estiver tudo certo, diminui o estoque e devolve os dados do livro.
3. O empréstimo é salvo no banco do emprestimo-service com prazo de 14 dias.
4. **RestClient → notificações:** envia os dados para registrar o aviso ao leitor. Se o serviço de notificações estiver fora do ar, o empréstimo continua valendo e o problema fica registrado no log.
5. O cliente recebe `201 Created`.

**Efeitos verificáveis:** `GET /livros/{id}` mostra o estoque reduzido e `GET /notificacoes?email=...` mostra a notificação criada.

### 5.2 Devolver um livro — `PUT /emprestimos/{id}/devolucao`

1. O emprestimo-service confere se o empréstimo ainda está ATIVO (409 se já foi devolvido).
2. **RestClient → catálogo:** `POST /livros/{id}/devolucao` soma 1 exemplar.
3. Marca o empréstimo como `DEVOLVIDO` e salva.
4. **RestClient → notificações:** registra a mensagem de agradecimento.

### 5.3 Resumo das comunicações

| De | Para | Tipo | Chamada |
|---|---|---|---|
| emprestimo-service | catalogo-service | Síncrona (RestClient) | `POST /livros/{id}/retirada` e `POST /livros/{id}/devolucao` |
| emprestimo-service | notificacao-service | Síncrona (RestClient) | `POST /notificacoes` |
