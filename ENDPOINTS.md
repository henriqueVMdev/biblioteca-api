# Documentação dos endpoints – Biblioteca CloudTech Solutions

URL base local: `http://localhost:8080`
URL base em produção: https://biblioteca-api-bfap.onrender.com

Todas as respostas são JSON. Nas requisições com corpo (POST e PUT), envie o cabeçalho `Content-Type: application/json`.

## O recurso Livro

| Campo | Tipo | Descrição | Exemplo |
|---|---|---|---|
| `id` | número | código de identificação, gerado pela API | `1` |
| `titulo` | texto | título do livro | `"Introdução à Programação"` |
| `autor` | texto | nome do autor | `"João Silva"` |
| `editora` | texto | editora responsável pela publicação | `"Tech Books"` |
| `ano` | número | ano de publicação | `2022` |
| `categoria` | texto | categoria do livro | `"Tecnologia"` |
| `status` | texto | `"Disponível"` ou `"Emprestado"` | `"Disponível"` |

## Resumo

| Método | Endpoint | Funcionalidade | Respostas |
|---|---|---|---|
| GET | `/` | Exibir mensagem de boas-vindas | 200 |
| GET | `/livros` | Listar todos os livros | 200 |
| GET | `/livros/{id}` | Consultar um livro pelo ID | 200, 404 |
| POST | `/livros/cadastrar` | Cadastrar um novo livro | 201, 400 |
| PUT | `/livros/alterar/{id}` | Atualizar informações de um livro | 200, 400, 404 |
| GET | `/documentacao` | Apresentar a documentação dos endpoints | 200 |

---

## GET `/`

Página inicial com a mensagem de boas-vindas.

**Resposta 200**
```json
{
  "mensagem": "Bem-vindo ao sistema de gerenciamento da Biblioteca CloudTech Solutions"
}
```

## GET `/livros`

Lista todos os livros cadastrados.

**Resposta 200**
```json
[
  {
    "id": 1,
    "titulo": "Introdução à Programação",
    "autor": "João Silva",
    "editora": "Tech Books",
    "ano": 2022,
    "categoria": "Tecnologia",
    "status": "Disponível"
  },
  {
    "id": 2,
    "titulo": "Redes de Computadores",
    "autor": "Carlos Mendes",
    "editora": "Net Books",
    "ano": 2021,
    "categoria": "Redes",
    "status": "Disponível"
  }
]
```

## GET `/livros/{id}`

Consulta um livro pelo identificador.

**Exemplo:** `GET /livros/2`

**Resposta 200**
```json
{
  "id": 2,
  "titulo": "Redes de Computadores",
  "autor": "Carlos Mendes",
  "editora": "Net Books",
  "ano": 2021,
  "categoria": "Redes",
  "status": "Disponível"
}
```

**Resposta 404 Not Found:** quando não existe livro com o id informado (ex.: `GET /livros/9999`). Corpo vazio.

## POST `/livros/cadastrar`

Cadastra um novo livro. O corpo vai sem `id`; a API gera o próximo id.

**Requisição**
```json
{
  "titulo": "Banco de Dados para Iniciantes",
  "autor": "Maria Souza",
  "editora": "EduTech",
  "ano": 2023,
  "categoria": "Informática",
  "status": "Disponível"
}
```

**Resposta 201 Created**
```json
{
  "id": 3,
  "titulo": "Banco de Dados para Iniciantes",
  "autor": "Maria Souza",
  "editora": "EduTech",
  "ano": 2023,
  "categoria": "Informática",
  "status": "Disponível"
}
```

**Resposta 400 Bad Request:** algum campo faltando, ou `status` diferente de `Disponível`/`Emprestado`.
```json
{ "mensagem": "status deve ser Disponível ou Emprestado" }
```

## PUT `/livros/alterar/{id}`

Substitui as informações do livro com o id informado.

**Exemplo:** `PUT /livros/alterar/3`
```json
{
  "titulo": "Banco de Dados Essencial",
  "autor": "Maria Souza",
  "editora": "EduTech",
  "ano": 2024,
  "categoria": "Banco de Dados",
  "status": "Emprestado"
}
```

**Resposta 200 OK**
```json
{
  "id": 3,
  "titulo": "Banco de Dados Essencial",
  "autor": "Maria Souza",
  "editora": "EduTech",
  "ano": 2024,
  "categoria": "Banco de Dados",
  "status": "Emprestado"
}
```

**Resposta 404 Not Found:** não existe livro com esse id.
**Resposta 400 Bad Request:** mesmas regras do cadastro.

## GET `/documentacao`

Lista os endpoints disponíveis.

**Resposta 200**
```json
{
  "endpoints": [
    "/",
    "/livros",
    "/livros/cadastrar",
    "/livros/alterar/{id}",
    "/livros/{id}",
    "/documentacao"
  ]
}
```
