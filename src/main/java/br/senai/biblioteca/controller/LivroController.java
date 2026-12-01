package br.senai.biblioteca.controller;

import br.senai.biblioteca.model.Livro;
import br.senai.biblioteca.repository.LivroRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class LivroController {

    record Mensagem(String mensagem) {}

    private final LivroRepository repository;

    public LivroController(LivroRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/")
    public Mensagem inicio() {
        return new Mensagem("Bem-vindo ao sistema de gerenciamento da Biblioteca CloudTech Solutions");
    }

    @GetMapping("/livros")
    public List<Livro> listar() {
        return repository.listar();
    }
}
