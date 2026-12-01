# Biblioteca CloudTech Solutions – API REST

API REST em **Java 21 + Spring Boot 4** para gerenciar o acervo de uma biblioteca: consultar livros, cadastrar novas obras e atualizar as informações dos livros existentes.

Projeto da Situação de Aprendizagem *Backend, DevOps e Computação em Nuvem* (Parte 2).

- **Repositório:** https://github.com/henriqueVMdev/biblioteca-api
- **API publicada (Railway):** _adicionar a URL pública após o deploy_
- **Documentação dos endpoints:** [ENDPOINTS.md](ENDPOINTS.md)
- **Relatório:** [RELATORIO.md](RELATORIO.md)

## Tecnologias

- Java 21 e Spring Boot 4 (Spring Web)
- Maven (com Maven Wrapper)
- JUnit 5 e MockMvc
- GitHub Actions (integração contínua)
- Railway (hospedagem)

## Estrutura

```
biblioteca-api/
├── src/main/java/br/senai/biblioteca/
│   ├── model/Livro.java                   # id, titulo, autor, editora, ano, categoria, status
│   ├── controller/LivroController.java    # endpoints da API
│   ├── repository/LivroRepository.java    # leitura e escrita do arquivo livros.json
│   └── BibliotecaApiApplication.java
├── src/main/resources/application.properties
├── src/test/java/br/senai/biblioteca/LivroControllerTest.java   # testes MockMvc
├── .github/workflows/ci.yml               # pipeline de CI
├── ENDPOINTS.md
├── RELATORIO.md
└── pom.xml
```

## Como executar

Requisito: Java 21 ou superior. Não é preciso instalar o Maven, o projeto traz o wrapper (`mvnw`).

```bash
./mvnw spring-boot:run      # sobe a API em http://localhost:8080
./mvnw test                 # executa os testes automatizados
./mvnw clean package        # gera target/biblioteca-api-1.0.0.jar
java -jar target/biblioteca-api-1.0.0.jar
```

No Windows use `mvnw.cmd` no lugar de `./mvnw`. Com o Maven instalado, `mvn spring-boot:run` e `mvn test` também funcionam.

### Variáveis de ambiente

| Variável | Padrão | Para que serve |
|---|---|---|
| `PORT` | `8080` | Porta HTTP. A Railway define essa variável automaticamente. |
| `DADOS_DIR` | `dados` | Pasta do arquivo `livros.json`. |

## Endpoints

| Método | Rota | Funcionalidade | Sucesso | Erros |
|---|---|---|---|---|
| GET | `/` | Mensagem de boas-vindas | 200 | – |
| GET | `/livros` | Lista todos os livros | 200 | – |
| GET | `/livros/{id}` | Consulta um livro pelo id | 200 | 404 |
| POST | `/livros/cadastrar` | Cadastra um novo livro | 201 | 400 |
| PUT | `/livros/alterar/{id}` | Atualiza as informações de um livro | 200 | 400, 404 |
| GET | `/documentacao` | Lista os endpoints da API | 200 | – |

Exemplos de requisição e resposta de cada um estão em [ENDPOINTS.md](ENDPOINTS.md).

## Testes automatizados

`LivroControllerTest` usa `@SpringBootTest` + `@AutoConfigureMockMvc`:

| # | Teste | Verifica |
|---|---|---|
| 1 | `paginaInicialRetorna200` | `GET /` → 200 e mensagem |
| 2 | `listagemRetornaListaDeLivros` | `GET /livros` → 200 e lista |
| 3 | `cadastroRetorna201` | `POST /livros/cadastrar` → 201 e dados cadastrados |
| 4 | `consultaPorIdRetornaOLivro` | `GET /livros/{id}` → dados do livro |
| 5 | `alteracaoAtualizaOLivro` | `PUT /livros/alterar/{id}` → 200 e dados atualizados |
| 6 | `livroInexistenteRetorna404` | `GET /livros/9999` → 404 |
| 7 | `documentacaoListaOsEndpoints` | `GET /documentacao` → lista de endpoints |
| extra | `alteracaoDeLivroInexistenteRetorna404` | `PUT` em id inexistente → 404 |
| extra | `cadastroComStatusInvalidoRetorna400` | status diferente de Disponível/Emprestado → 400 |

Cada teste cadastra o livro de que precisa, então a ordem de execução não interfere. Os testes gravam em `target/dados-teste`.

## Integração contínua

`.github/workflows/ci.yml` roda a cada push e em pull requests para `main` e `develop`, com um step para cada etapa: download do código, configuração do Java 21, instalação das dependências, compilação, testes e resumo do resultado.

## Deploy na Railway

1. Em [railway.app](https://railway.app), **New Project → Deploy from GitHub repo → biblioteca-api**.
2. A Railway detecta o projeto Maven, compila e executa o `.jar`. A porta vem da variável `PORT` (`server.port=${PORT:8080}` no `application.properties`).
3. Em **Settings → Networking → Generate Domain**, gere a URL pública.
4. Com o deploy automático ligado na `main`, cada merge na `main` publica uma nova versão.

## Fluxo de versionamento

- `main`: versão estável, publicada na Railway.
- `develop`: integração das funcionalidades.
- `feature/*`: uma branch por funcionalidade, integrada na `develop` por pull request.

Branches: `feature/model-livro`, `feature/persistencia-arquivo`, `feature/pagina-inicial-listagem`, `feature/cadastro-livro`, `feature/alteracao-livro`, `feature/consulta-por-id`, `feature/documentacao`, `feature/testes`, `feature/pipeline-ci`, `feature/deploy-railway`, `docs/readme-endpoints-relatorio`.

## Decisões onde o enunciado não define

- **Armazenamento:** arquivo `livros.json`, lido ao iniciar e regravado a cada alteração. Quando o arquivo não existe, o acervo começa com os dois livros dos exemplos do enunciado. Na Railway o disco é temporário: um novo deploy volta ao acervo inicial, a não ser que um volume seja montado e apontado por `DADOS_DIR`.
- **PUT com id inexistente:** responde 404, como o `GET /livros/{id}`.
- **Validação:** cadastro e alteração exigem todos os campos e `status` igual a `Disponível` ou `Emprestado`; senão, 400.
- **Exclusão:** o enunciado não pede `DELETE`, então ele não foi criado.
