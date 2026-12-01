package br.senai.biblioteca.model;

/**
 * Livro do acervo. O id é gerado pela aplicação no cadastro.
 * status: "Disponível" ou "Emprestado".
 */
public record Livro(Long id, String titulo, String autor, String editora, Integer ano, String categoria, String status) {

    public Livro comId(Long novoId) {
        return new Livro(novoId, titulo, autor, editora, ano, categoria, status);
    }
}
