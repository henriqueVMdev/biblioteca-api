package br.senai.biblioteca;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.dados-dir=target/dados-teste")
@AutoConfigureMockMvc
class LivroControllerTest {

    private static final String NOVO_LIVRO = """
            {
              "titulo": "Banco de Dados para Iniciantes",
              "autor": "Maria Souza",
              "editora": "EduTech",
              "ano": 2023,
              "categoria": "Informática",
              "status": "Disponível"
            }
            """;

    private static final String LIVRO_ALTERADO = """
            {
              "titulo": "Banco de Dados Essencial",
              "autor": "Maria Souza",
              "editora": "EduTech",
              "ano": 2024,
              "categoria": "Banco de Dados",
              "status": "Emprestado"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    // 1. GET / retorna HTTP 200
    @Test
    void paginaInicialRetorna200() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem")
                        .value("Bem-vindo ao sistema de gerenciamento da Biblioteca CloudTech Solutions"));
    }

    // 2. GET /livros retorna uma lista e HTTP 200
    @Test
    void listagemRetornaListaDeLivros() throws Exception {
        mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // 3. POST /livros/cadastrar cadastra o livro e retorna HTTP 201
    @Test
    void cadastroRetorna201() throws Exception {
        mockMvc.perform(post("/livros/cadastrar").contentType(MediaType.APPLICATION_JSON).content(NOVO_LIVRO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.titulo").value("Banco de Dados para Iniciantes"))
                .andExpect(jsonPath("$.autor").value("Maria Souza"))
                .andExpect(jsonPath("$.editora").value("EduTech"))
                .andExpect(jsonPath("$.ano").value(2023))
                .andExpect(jsonPath("$.categoria").value("Informática"))
                .andExpect(jsonPath("$.status").value("Disponível"));
    }

    // 4. GET /livros/{id} retorna os dados do livro solicitado
    @Test
    void consultaPorIdRetornaOLivro() throws Exception {
        long id = cadastrarLivro();
        mockMvc.perform(get("/livros/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.titulo").value("Banco de Dados para Iniciantes"))
                .andExpect(jsonPath("$.autor").value("Maria Souza"));
    }

    // 5. PUT /livros/alterar/{id} atualiza as informações do livro
    @Test
    void alteracaoAtualizaOLivro() throws Exception {
        long id = cadastrarLivro();
        mockMvc.perform(put("/livros/alterar/" + id).contentType(MediaType.APPLICATION_JSON).content(LIVRO_ALTERADO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.titulo").value("Banco de Dados Essencial"))
                .andExpect(jsonPath("$.ano").value(2024))
                .andExpect(jsonPath("$.categoria").value("Banco de Dados"))
                .andExpect(jsonPath("$.status").value("Emprestado"));

        // confere que a alteração ficou gravada
        mockMvc.perform(get("/livros/" + id))
                .andExpect(jsonPath("$.titulo").value("Banco de Dados Essencial"))
                .andExpect(jsonPath("$.status").value("Emprestado"));
    }

    // 6. GET /livros/{id} com id não cadastrado retorna HTTP 404
    @Test
    void livroInexistenteRetorna404() throws Exception {
        mockMvc.perform(get("/livros/9999"))
                .andExpect(status().isNotFound());
    }

    // 7. GET /documentacao retorna as informações dos endpoints
    @Test
    void documentacaoListaOsEndpoints() throws Exception {
        mockMvc.perform(get("/documentacao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.endpoints").isArray())
                .andExpect(jsonPath("$.endpoints", hasItems(
                        "/", "/livros", "/livros/cadastrar", "/livros/alterar/{id}", "/livros/{id}", "/documentacao")));
    }

    // Extras: casos de erro das decisões tomadas onde o enunciado não define
    @Test
    void alteracaoDeLivroInexistenteRetorna404() throws Exception {
        mockMvc.perform(put("/livros/alterar/9999").contentType(MediaType.APPLICATION_JSON).content(LIVRO_ALTERADO))
                .andExpect(status().isNotFound());
    }

    @Test
    void cadastroComStatusInvalidoRetorna400() throws Exception {
        String invalido = NOVO_LIVRO.replace("Disponível", "Perdido");
        mockMvc.perform(post("/livros/cadastrar").contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest());
    }

    private long cadastrarLivro() throws Exception {
        String resposta = mockMvc.perform(post("/livros/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON).content(NOVO_LIVRO))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(resposta, "$.id")).longValue();
    }
}
