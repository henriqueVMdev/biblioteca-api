# Relatório – API de Gerenciamento de Biblioteca

**Situação de Aprendizagem:** Backend, DevOps e Computação em Nuvem – Parte 2
**Equipe:** Henrique de Paula Valim Melo
**Repositório (código-fonte e histórico de commits):** https://github.com/henriqueVMdev/biblioteca-api
**Aplicação publicada no Render:** https://biblioteca-api-bfap.onrender.com
**Documento dos endpoints:** [ENDPOINTS.md](ENDPOINTS.md)

> Os prints ficam em `docs/prints/`.
> Os prints das requisições foram feitos no Thunder Client (VS Code) em 04/12/2026 e mostram método, URL, status HTTP e corpo da resposta. Os prints dos testes são do terminal do VS Code com `./mvnw test`.

---

## 1. Visão geral

A biblioteca controlava o acervo à mão, o que dificultava consultar livros disponíveis, cadastrar obras novas e atualizar as existentes. A API resolve isso com seis endpoints HTTP e passa por um fluxo DevOps completo:

```mermaid
flowchart LR
    A[Desenvolvimento<br/>feature/*] -->|push + PR| B[GitHub]
    B --> C{GitHub Actions<br/>dependências, compilação, testes}
    C -->|falhou| A
    C -->|passou| D[merge develop → main]
    D -->|deploy automático| E[Render<br/>URL pública]
    E --> F[Testes no Thunder Client<br/>em produção]
```

| Etapa | Ferramenta | Resultado |
|---|---|---|
| Desenvolvimento | Java 21 + Spring Boot 4 | API com pacotes `model`, `controller` e `repository` |
| Versionamento | Git + GitHub | branches `main`, `develop` e uma `feature/*` por funcionalidade, todas integradas por pull request |
| Testes manuais | Thunder Client | 7 requisições local e em produção |
| Testes automatizados | JUnit 5 + MockMvc | 9 testes, todos aprovados |
| Integração contínua | GitHub Actions | build e testes automáticos a cada push |
| Publicação | Render | deploy automático a cada merge na `main` |

### CI e CD neste projeto

- **Integração contínua:** cada push dispara o `ci.yml`, que instala as dependências, compila e roda os testes. Um erro aparece no PR antes de chegar na `main`.
- **Entrega contínua / deploy automatizado:** o Render acompanha a `main`; o merge gera um build e publica a nova versão sem nenhum passo manual.
- Juntas, as duas etapas dão **qualidade** (só entra código testado), **agilidade** (publicar é fazer merge) e **menos falhas** (sem cópia manual de arquivos para o servidor).

---

## 2. Endpoints funcionando

| Método | Endpoint | Status esperado | Resultado |
|---|---|---|---|
| GET | `/` | 200 | ✅ |
| GET | `/livros` | 200 | ✅ |
| POST | `/livros/cadastrar` | 201 | ✅ |
| GET | `/livros/{id}` | 200 / 404 | ✅ |
| PUT | `/livros/alterar/{id}` | 200 | ✅ |
| GET | `/documentacao` | 200 | ✅ |

Detalhes de cada endpoint, com exemplos de requisição e resposta: [ENDPOINTS.md](ENDPOINTS.md).

---

## 3. Testes manuais – Thunder Client (local)

| # | Requisição | Corpo | Esperado |
|---|---|---|---|
| 1 | GET `http://localhost:8080/` | – | 200, mensagem de boas-vindas |
| 2 | GET `http://localhost:8080/livros` | – | 200, lista |
| 3 | POST `http://localhost:8080/livros/cadastrar` | livro "Banco de Dados para Iniciantes" | 201 |
| 4 | GET `http://localhost:8080/livros/2` | – | 200, "Redes de Computadores" |
| 5 | PUT `http://localhost:8080/livros/alterar/3` | livro "Banco de Dados Essencial" | 200 |
| 6 | GET `http://localhost:8080/livros/9999` | – | 404 |
| 7 | GET `http://localhost:8080/documentacao` | – | 200, lista de endpoints |

![1 - GET /](docs/prints/local-1-inicio.png)
![2 - GET /livros](docs/prints/local-2-livros.png)
![3 - POST /livros/cadastrar](docs/prints/local-3-cadastrar.png)
![4 - GET /livros/2](docs/prints/local-4-por-id.png)
![5 - PUT /livros/alterar/3](docs/prints/local-5-alterar.png)
![6 - GET /livros/9999](docs/prints/local-6-404.png)
![7 - GET /documentacao](docs/prints/local-7-documentacao.png)

---

## 4. Testes automatizados – JUnit 5 e MockMvc

Código-fonte: [`src/test/java/br/senai/biblioteca/LivroControllerTest.java`](src/test/java/br/senai/biblioteca/LivroControllerTest.java)

| # | Teste pedido | Método de teste |
|---|---|---|
| 1 | GET `/` retorna 200 | `paginaInicialRetorna200` |
| 2 | GET `/livros` retorna lista e 200 | `listagemRetornaListaDeLivros` |
| 3 | POST `/livros/cadastrar` retorna 201 | `cadastroRetorna201` |
| 4 | GET `/livros/{id}` retorna o livro | `consultaPorIdRetornaOLivro` |
| 5 | PUT `/livros/alterar/{id}` atualiza | `alteracaoAtualizaOLivro` |
| 6 | id inexistente retorna 404 | `livroInexistenteRetorna404` |
| 7 | GET `/documentacao` lista os endpoints | `documentacaoListaOsEndpoints` |

Execução com Maven (`./mvnw test`):
```
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

![Testes aprovados](docs/prints/testes-maven.png)

---

## 5. Versionamento – Git e GitHub

O repositório tem o código-fonte, os modelos, o controlador, o repositório de dados, os testes, o `pom.xml` e o `README.md`. Cada funcionalidade foi feita numa branch própria e entrou na `develop` por pull request; a `develop` foi integrada na `main` no fim.

![Histórico de commits](docs/prints/commits.png)
![Pull requests](docs/prints/pull-requests.png)

---

## 6. Integração contínua – GitHub Actions

Arquivo: [`.github/workflows/ci.yml`](.github/workflows/ci.yml)

| Etapa pedida | Step do workflow |
|---|---|
| 1. Download do código-fonte | `actions/checkout` |
| 2. Configuração do Java | `actions/setup-java` (Temurin 21, cache Maven) |
| 3. Instalação das dependências | `mvn dependency:resolve dependency:resolve-plugins` |
| 4. Compilação | `mvn compile` |
| 5. Testes JUnit 5 + MockMvc | `mvn test` |
| 6. Resultado | aba Actions + resumo com a contagem de testes |

![GitHub Actions](docs/prints/github-actions.png)

---

## 7. Deploy no Render

1. New → Web Service → repositório `biblioteca-api`, branch `main`, runtime **Docker**, plano Free.
2. O Render monta a imagem do `Dockerfile` (Maven + Java 21) e executa o `.jar`.
3. A porta é lida da variável `PORT`, definida pelo Render (`server.port=${PORT:8080}`).
4. A URL pública `.onrender.com` aparece no topo do serviço; com Auto-Deploy, cada merge na `main` publica uma nova versão.

**URL pública:** https://biblioteca-api-bfap.onrender.com

![Render](docs/prints/render.png)

### Testes em produção (Thunder Client)

As mesmas 7 requisições da seção 3, trocando `http://localhost:8080` pela URL do Render.

![Produção 1 - GET /](docs/prints/prod-1-inicio.png)
![Produção 2 - GET /livros](docs/prints/prod-2-livros.png)
![Produção 3 - POST /livros/cadastrar](docs/prints/prod-3-cadastrar.png)
![Produção 4 - GET /livros/2](docs/prints/prod-4-por-id.png)
![Produção 5 - PUT /livros/alterar/3](docs/prints/prod-5-alterar.png)
![Produção 6 - GET /livros/9999](docs/prints/prod-6-404.png)
![Produção 7 - GET /documentacao](docs/prints/prod-7-documentacao.png)

---

## 8. Análise, problemas e melhorias

**Requisitos:** todos os endpoints, testes, pipeline e publicação pedidos foram atendidos (seções 2 a 7).

**Decisões tomadas onde o enunciado não define**
- Os dados ficam no arquivo `livros.json` (leitura e escrita de arquivo com Spring Boot). Assim o acervo não se perde quando a aplicação reinicia. Quando o arquivo não existe, a API começa com os dois livros dos exemplos do enunciado.
- `PUT` em id inexistente responde 404, igual ao `GET /livros/{id}`.
- Cadastro e alteração validam os campos e aceitam só `Disponível` ou `Emprestado` no `status` (400 caso contrário).

**Problemas de ambiente tratados**
- O Render escolhe a porta da aplicação pela variável `PORT`; sem `server.port=${PORT:8080}` a aplicação subiria na 8080 e ficaria inacessível.
- A versão do Java do pipeline (21) é a mesma do `pom.xml`, para o build no GitHub Actions e no Render ser igual ao local.

**Melhorias propostas**
- Trocar o arquivo JSON por um banco gerenciado (PostgreSQL no Render): o disco do container é apagado a cada deploy.
- Adicionar exclusão de livros e busca por título ou status.
- Proteger a `main` exigindo o pipeline verde antes do merge.
