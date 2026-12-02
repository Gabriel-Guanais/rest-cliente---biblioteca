package br.edu.biblioteca.catalogo.controller;

import br.edu.biblioteca.catalogo.model.Livro;
import br.edu.biblioteca.catalogo.service.LivroService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * API REST de livros (catálogo).
 *   GET    /livros                 → lista todos os livros
 *   GET    /livros/{id}            → busca um livro
 *   POST   /livros                 → cadastra um livro
 *   PUT    /livros/{id}            → atualiza um livro
 *   DELETE /livros/{id}            → remove um livro
 *   POST   /livros/{id}/retirada   → tira 1 exemplar (usado pelo emprestimo-service)
 *   POST   /livros/{id}/devolucao  → devolve 1 exemplar (usado pelo emprestimo-service)
 */
@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroService service;

    public LivroController(LivroService service) {
        this.service = service;
    }

    @GetMapping
    public List<Livro> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Livro buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Livro cadastrar(@RequestBody Livro livro) {
        return service.cadastrar(livro);
    }

    @PutMapping("/{id}")
    public Livro atualizar(@PathVariable Long id, @RequestBody Livro livro) {
        return service.atualizar(id, livro);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        service.remover(id);
    }

    /** Usado pelo emprestimo-service: tira 1 exemplar (409 se não houver). */
    @PostMapping("/{id}/retirada")
    public Livro retirar(@PathVariable Long id) {
        return service.retirarExemplar(id);
    }

    /** Usado pelo emprestimo-service: devolve 1 exemplar. */
    @PostMapping("/{id}/devolucao")
    public Livro devolver(@PathVariable Long id) {
        return service.devolverExemplar(id);
    }
}
