package br.edu.biblioteca.emprestimo.controller;

import br.edu.biblioteca.emprestimo.dto.NovoEmprestimoRequest;
import br.edu.biblioteca.emprestimo.model.Emprestimo;
import br.edu.biblioteca.emprestimo.model.StatusEmprestimo;
import br.edu.biblioteca.emprestimo.service.EmprestimoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST de empréstimos.
 *   GET  /emprestimos                  → lista todos (filtro opcional ?status=ATIVO ou DEVOLVIDO)
 *   GET  /emprestimos/{id}             → busca um empréstimo
 *   POST /emprestimos                  → registra um empréstimo
 *   PUT  /emprestimos/{id}/devolucao   → registra a devolução
 */
@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final EmprestimoService service;

    public EmprestimoController(EmprestimoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Emprestimo> listar(@RequestParam(required = false) StatusEmprestimo status) {
        return service.listar(status);
    }

    @GetMapping("/{id}")
    public Emprestimo buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Emprestimo emprestar(@RequestBody NovoEmprestimoRequest request) {
        return service.emprestar(request);
    }

    @PutMapping("/{id}/devolucao")
    public Emprestimo devolver(@PathVariable Long id) {
        return service.devolver(id);
    }
}
