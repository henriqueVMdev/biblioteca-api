package br.senai.biblioteca.repository;

import br.senai.biblioteca.model.Livro;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Guarda o acervo no arquivo livros.json.
 * Lê o arquivo ao iniciar e reescreve a cada alteração. Se o arquivo ainda
 * não existir, começa com os livros de exemplo do enunciado.
 * A pasta vem da variável de ambiente DADOS_DIR.
 */
@Repository
public class LivroRepository {

    private final JsonMapper mapper;
    private final Path arquivo;
    private final List<Livro> livros;

    public LivroRepository(JsonMapper mapper, @Value("${app.dados-dir}") String pasta) {
        this.mapper = mapper;
        this.arquivo = Path.of(pasta, "livros.json");
        this.livros = Files.exists(arquivo) ? ler() : livrosIniciais();
    }

    public synchronized List<Livro> listar() {
        return List.copyOf(livros);
    }

    public synchronized Optional<Livro> buscar(Long id) {
        return livros.stream().filter(l -> l.id().equals(id)).findFirst();
    }

    public synchronized Livro cadastrar(Livro dados) {
        long proximoId = livros.stream().mapToLong(Livro::id).max().orElse(0) + 1;
        Livro novo = dados.comId(proximoId);
        livros.add(novo);
        gravar();
        return novo;
    }

    public synchronized Optional<Livro> alterar(Long id, Livro dados) {
        for (int i = 0; i < livros.size(); i++) {
            if (livros.get(i).id().equals(id)) {
                Livro alterado = dados.comId(id);
                livros.set(i, alterado);
                gravar();
                return Optional.of(alterado);
            }
        }
        return Optional.empty();
    }

    private List<Livro> ler() {
        return new ArrayList<>(mapper.readValue(arquivo.toFile(),
                mapper.getTypeFactory().constructCollectionType(List.class, Livro.class)));
    }

    private void gravar() {
        try {
            Files.createDirectories(arquivo.getParent());
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível criar a pasta " + arquivo.getParent(), e);
        }
        mapper.writerWithDefaultPrettyPrinter().writeValue(arquivo.toFile(), livros);
    }

    private static List<Livro> livrosIniciais() {
        return new ArrayList<>(List.of(
                new Livro(1L, "Introdução à Programação", "João Silva", "Tech Books", 2022, "Tecnologia", "Disponível"),
                new Livro(2L, "Redes de Computadores", "Carlos Mendes", "Net Books", 2021, "Redes", "Disponível")));
    }
}
