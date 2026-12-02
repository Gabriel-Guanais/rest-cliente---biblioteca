package br.edu.biblioteca.notificacao.controller;

import br.edu.biblioteca.notificacao.dto.NotificacaoRequest;
import br.edu.biblioteca.notificacao.model.Notificacao;
import br.edu.biblioteca.notificacao.service.NotificacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST de notificações.
 *   GET  /notificacoes                     → todas, da mais nova para a mais antiga
 *   GET  /notificacoes?email=maria@x.com   → só as de um leitor
 *   GET  /notificacoes/{id}                → uma notificação
 *   POST /notificacoes                     → cria uma notificação (chamado pelo emprestimo-service)
 */
@RestController
@RequestMapping("/notificacoes")
public class NotificacaoController {

    private final NotificacaoService service;

    public NotificacaoController(NotificacaoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Notificacao> listar(@RequestParam(required = false) String email) {
        return service.listar(email);
    }

    @GetMapping("/{id}")
    public Notificacao buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Notificacao criar(@RequestBody NotificacaoRequest request) {
        return service.criar(request);
    }
}
