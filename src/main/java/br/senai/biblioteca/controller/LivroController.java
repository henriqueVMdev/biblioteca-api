package br.senai.biblioteca.controller;

import br.senai.biblioteca.model.Livro;
import br.senai.biblioteca.repository.LivroRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class LivroController {

    record Mensagem(String mensagem) {}

    record Documentacao(List<String> endpoints) {}

    private static final List<String> STATUS_VALIDOS = List.of("Disponível", "Emprestado");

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

    @GetMapping("/livros/{id}")
    public ResponseEntity<Livro> buscar(@PathVariable Long id) {
        return ResponseEntity.of(repository.buscar(id));
    }

    @PostMapping("/livros/cadastrar")
    public ResponseEntity<?> cadastrar(@RequestBody Livro livro) {
        String erro = validar(livro);
        if (erro != null) {
            return ResponseEntity.badRequest().body(new Mensagem(erro));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.cadastrar(livro));
    }

    @PutMapping("/livros/alterar/{id}")
    public ResponseEntity<?> alterar(@PathVariable Long id, @RequestBody Livro livro) {
        String erro = validar(livro);
        if (erro != null) {
            return ResponseEntity.badRequest().body(new Mensagem(erro));
        }
        return ResponseEntity.of(repository.alterar(id, livro));
    }

    @GetMapping("/documentacao")
    public Documentacao documentacao() {
        return new Documentacao(List.of(
                "/",
                "/livros",
                "/livros/cadastrar",
                "/livros/alterar/{id}",
                "/livros/{id}",
                "/documentacao"));
    }

    private static String validar(Livro l) {
        if (vazio(l.titulo()) || vazio(l.autor()) || vazio(l.editora()) || l.ano() == null || vazio(l.categoria())) {
            return "Informe titulo, autor, editora, ano, categoria e status";
        }
        if (!STATUS_VALIDOS.contains(l.status())) {
            return "status deve ser Disponível ou Emprestado";
        }
        return null;
    }

    private static boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
