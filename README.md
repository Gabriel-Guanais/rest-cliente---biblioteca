# 📚 Biblioteca — Microsserviços com Spring Boot e RestClient

Projeto final da disciplina de APIs e Microsserviços (TADS).
**Integrantes:** Gabriel Correa e Fernando Washington

Sistema de empréstimo de livros dividido em **3 microsserviços** que se comunicam por HTTP usando **RestClient** (Opção A — comunicação síncrona).

| Serviço | Porta | Responsabilidade |
|---|---|---|
| `catalogo-service` | 8081 | Livros e exemplares disponíveis |
| `emprestimo-service` | 8082 | Empréstimos e devoluções (chama os outros dois) |
| `notificacao-service` | 8083 | Avisos aos leitores |

📄 **Documentação completa (domínio, arquitetura, diagramas e fluxo de dados):** [docs/DOCUMENTACAO.md](docs/DOCUMENTACAO.md)

---

## ✅ Pré-requisitos

**Opção 1 (recomendada):** apenas o [Docker Desktop](https://www.docker.com/products/docker-desktop/) instalado e aberto.

**Opção 2 (rodar pela IDE):** Java 17+ (JDK) e IntelliJ IDEA (ou outra IDE com Maven).

Não há dependências externas (nenhum banco ou mensageria para instalar): cada serviço usa um banco H2 próprio, salvo em arquivo.

---

## 🚀 Como executar — Opção 1: Docker (um comando)

Na pasta raiz do projeto:

```bash
docker compose up --build
```

A primeira vez demora alguns minutos (o Docker baixa o Maven e as dependências e compila os 3 serviços). Quando aparecerem no terminal as linhas `Started CatalogoApplication`, `Started EmprestimoApplication` e `Started NotificacaoApplication`, está tudo pronto.

Para parar: `Ctrl + C` e depois `docker compose down`.
Para apagar também os dados salvos: `docker compose down -v`.

## 🛠️ Como executar — Opção 2: pela IDE

1. No IntelliJ, abra cada pasta (`catalogo-service`, `notificacao-service`, `emprestimo-service`) como projeto Maven.
2. Rode as classes `main`: `CatalogoApplication`, `NotificacaoApplication` e `EmprestimoApplication`.
   (Ou pelo terminal, em cada pasta: `mvn spring-boot:run`.)

Nenhuma configuração extra é necessária: por padrão o emprestimo-service procura os outros serviços em `localhost:8081` e `localhost:8083`.

---

## 🔎 Onde ver o funcionamento

| O quê | Endereço |
|---|---|
| Livros | http://localhost:8081/livros |
| Empréstimos | http://localhost:8082/emprestimos |
| Notificações | http://localhost:8083/notificacoes |
| Banco H2 de cada serviço | http://localhost:8081/h2-console (troque a porta para 8082/8083) — JDBC URL `jdbc:h2:file:./data/catalogo-db` (ou `emprestimo-db` / `notificacao-db`), usuário `sa`, senha vazia |

## 🧪 Testando (roteiro da demonstração)

Importe no **Postman** o arquivo [`demo/biblioteca.postman_collection.json`](demo/biblioteca.postman_collection.json) e execute as requisições na ordem (1 a 12).
Se preferir, use [`demo/requisicoes.http`](demo/requisicoes.http) no IntelliJ ou no VS Code (extensão *REST Client*).

Exemplo rápido com `curl`:

```bash
# Emprestar o livro 3 ("Código Limpo", 1 exemplar)
curl -X POST http://localhost:8082/emprestimos \
  -H "Content-Type: application/json" \
  -d '{"livroId":3,"nomeLeitor":"Maria Souza","emailLeitor":"maria@email.com"}'

curl http://localhost:8081/livros/3          # quantidadeDisponivel caiu para 0
curl http://localhost:8083/notificacoes      # notificação "Devolva até ..." criada

# Devolver
curl -X PUT http://localhost:8082/emprestimos/1/devolucao
```

---

## 📁 Estrutura do repositório

```
biblioteca-microsservicos/
├── docker-compose.yml          # sobe os 3 serviços
├── docs/DOCUMENTACAO.md        # documentação exigida (seção 4.1)
├── demo/                       # coleção do Postman e arquivo .http
├── catalogo-service/           # :8081
├── emprestimo-service/         # :8082
└── notificacao-service/        # :8083
```

Cada serviço segue a mesma organização de pacotes:

```
src/main/java/br/edu/biblioteca/<servico>/
├── controller/   # endpoints REST
├── service/      # regras de negócio
├── repository/   # acesso ao banco (Spring Data JPA)
├── model/        # entidades (tabelas)
├── dto/          # objetos de entrada/saída
├── client/       # chamadas HTTP para outros serviços (RestClient)
└── config/       # dados iniciais
```

## ❗ Problemas comuns

- **`port is already allocated`** — outra coisa está usando a porta. Rode `docker ps`, pare o contêiner com `docker stop <nome>` e tente de novo.
- **Empréstimo responde 503** — o `catalogo-service` não está rodando.
- **Empréstimo funciona mas não aparece notificação** — o `notificacao-service` não está rodando (o aviso de erro aparece no log do emprestimo-service).
