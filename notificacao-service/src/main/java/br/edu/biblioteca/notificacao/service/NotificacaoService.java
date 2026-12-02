package br.edu.biblioteca.notificacao.service;

import br.edu.biblioteca.notificacao.dto.NotificacaoRequest;
import br.edu.biblioteca.notificacao.model.Notificacao;
import br.edu.biblioteca.notificacao.repository.NotificacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Monta a mensagem para o leitor e salva no banco.
 * (Em um sistema real, aqui também seria enviado um e-mail.)
 */
@Service
public class NotificacaoService {

    private static final Logger log = LoggerFactory.getLogger(NotificacaoService.class);
    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final NotificacaoRepository repository;

    public NotificacaoService(NotificacaoRepository repository) {
        this.repository = repository;
    }

    public List<Notificacao> listar(String email) {
        if (email != null && !email.isBlank()) {
            return repository.findByEmailOrderByDataHoraDesc(email);
        }
        return repository.findAllByOrderByDataHoraDesc();
    }

    public Notificacao buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notificação " + id + " não encontrada"));
    }

    public Notificacao criar(NotificacaoRequest req) {
        Notificacao n = new Notificacao();
        n.setEmprestimoId(req.emprestimoId());
        n.setDestinatario(req.nomeLeitor());
        n.setEmail(req.emailLeitor());
        n.setDataHora(LocalDateTime.now());

        if ("EMPRESTIMO".equals(req.tipo())) {
            String prazo = req.dataPrevistaDevolucao() == null ? "a data combinada"
                    : req.dataPrevistaDevolucao().format(DATA_BR);
            n.setTipo("CONFIRMACAO_EMPRESTIMO");
            n.setMensagem("Olá, " + req.nomeLeitor() + "! Seu empréstimo do livro '"
                    + req.tituloLivro() + "' foi registrado. Devolva até " + prazo + ".");
        } else if ("DEVOLUCAO".equals(req.tipo())) {
            n.setTipo("CONFIRMACAO_DEVOLUCAO");
            n.setMensagem("Olá, " + req.nomeLeitor() + "! Recebemos a devolução do livro '"
                    + req.tituloLivro() + "'. Obrigado!");
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tipo deve ser EMPRESTIMO ou DEVOLUCAO");
        }

        n = repository.save(n);
        log.info("[Notificação] Para {}: {}", n.getEmail(), n.getMensagem());
        return n;
    }
}
