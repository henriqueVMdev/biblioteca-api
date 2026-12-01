# Biblioteca CloudTech Solutions – API REST

API REST em **Java 21 + Spring Boot 4** para gerenciar o acervo de uma biblioteca: consultar livros, cadastrar novas obras e atualizar as informações dos livros existentes.

Projeto da Situação de Aprendizagem *Backend, DevOps e Computação em Nuvem* (Parte 2).

- **Repositório:** https://github.com/henriqueVMdev/biblioteca-api
- **API publicada (Render):** https://biblioteca-api-bfap.onrender.com
- **Documentação dos endpoints:** [ENDPOINTS.md](ENDPOINTS.md)
- **Relatório:** [RELATORIO.md](RELATORIO.md)

## Tecnologias

- Java 21 e Spring Boot 4 (Spring Web)
- Maven (com Maven Wrapper)
- JUnit 5 e MockMvc
- GitHub Actions (integração contínua)
- Render (hospedagem)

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
| `PORT` | `8080` | Porta HTTP. O Render define essa variável automaticamente. |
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

## Deploy no Render

1. Em [render.com](https://render.com), entre com o GitHub e clique em **New → Web Service**.
2. Escolha o repositório **biblioteca-api**, branch **main**. O Render detecta o `Dockerfile` e usa o runtime **Docker**.
3. Plano **Free** e **Create Web Service**. O Render monta a imagem (compila com Maven e gera o `.jar`) e sobe a aplicação.
4. A porta vem da variável `PORT`, que o Render define sozinho (`server.port=${PORT:8080}`). Não é preciso configurar nada.
5. A URL pública aparece no topo do serviço (`https://biblioteca-api.onrender.com` ou parecida).
6. Com **Auto-Deploy** ligado, cada merge na `main` publica uma nova versão.

No plano gratuito o serviço "dorme" depois de 15 minutos sem acesso; a primeira requisição depois disso demora cerca de um minuto para responder.

## Fluxo de versionamento

- `main`: versão estável, publicada no Render.
- `develop`: integração das funcionalidades.
- `feature/*`: uma branch por funcionalidade, integrada na `develop` por pull request.

Branches: `feature/model-livro`, `feature/persistencia-arquivo`, `feature/pagina-inicial-listagem`, `feature/cadastro-livro`, `feature/alteracao-livro`, `feature/consulta-por-id`, `feature/documentacao`, `feature/testes`, `feature/pipeline-ci`, `feature/deploy-railway`, `feature/deploy-render`, `docs/readme-endpoints-relatorio`.

## Decisões onde o enunciado não define

- **Armazenamento:** arquivo `livros.json`, lido ao iniciar e regravado a cada alteração. Quando o arquivo não existe, o acervo começa com os dois livros dos exemplos do enunciado. No Render o disco é temporário: um novo deploy volta ao acervo inicial, a não ser que um disco persistente (plano pago do Render) seja montado e apontado por `DADOS_DIR`.
- **PUT com id inexistente:** responde 404, como o `GET /livros/{id}`.
- **Validação:** cadastro e alteração exigem todos os campos e `status` igual a `Disponível` ou `Emprestado`; senão, 400.
- **Exclusão:** o enunciado não pede `DELETE`, então ele não foi criado.
