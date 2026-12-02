package br.edu.biblioteca.emprestimo.service;

import br.edu.biblioteca.emprestimo.client.CatalogoClient;
import br.edu.biblioteca.emprestimo.client.NotificacaoClient;
import br.edu.biblioteca.emprestimo.dto.LivroDTO;
import br.edu.biblioteca.emprestimo.dto.NovoEmprestimoRequest;
import br.edu.biblioteca.emprestimo.model.Emprestimo;
import br.edu.biblioteca.emprestimo.model.StatusEmprestimo;
import br.edu.biblioteca.emprestimo.repository.EmprestimoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

/**
 * Regras de negócio dos empréstimos.
 */
@Service
public class EmprestimoService {

    /** Prazo padrão de devolução. */
    private static final int DIAS_DE_EMPRESTIMO = 14;

    private final EmprestimoRepository repository;
    private final CatalogoClient catalogoClient;
    private final NotificacaoClient notificacaoClient;

    public EmprestimoService(EmprestimoRepository repository,
                             CatalogoClient catalogoClient,
                             NotificacaoClient notificacaoClient) {
        this.repository = repository;
        this.catalogoClient = catalogoClient;
        this.notificacaoClient = notificacaoClient;
    }

    public List<Emprestimo> listar(StatusEmprestimo status) {
        return status == null ? repository.findAll() : repository.findByStatus(status);
    }

    public Emprestimo buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Empréstimo " + id + " não encontrado"));
    }

    /**
     * Fluxo de um novo empréstimo:
     *  1. Valida os dados recebidos.
     *  2. RestClient → catálogo: tira 1 exemplar (404 se o livro não existe, 409 se acabou).
     *  3. Salva o empréstimo no banco.
     *  4. RestClient → notificações: registra o aviso com o prazo de devolução.
     */
    public Emprestimo emprestar(NovoEmprestimoRequest req) {
        if (req.livroId() == null || req.nomeLeitor() == null || req.nomeLeitor().isBlank()
                || req.emailLeitor() == null || req.emailLeitor().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Informe livroId, nomeLeitor e emailLeitor");
        }

        LivroDTO livro = catalogoClient.retirarExemplar(req.livroId());

        Emprestimo e = new Emprestimo();
        e.setLivroId(livro.id());
        e.setTituloLivro(livro.titulo());
        e.setNomeLeitor(req.nomeLeitor());
        e.setEmailLeitor(req.emailLeitor());
        e.setDataEmprestimo(LocalDate.now());
        e.setDataPrevistaDevolucao(LocalDate.now().plusDays(DIAS_DE_EMPRESTIMO));
        e.setStatus(StatusEmprestimo.ATIVO);
        e = repository.save(e);

        notificacaoClient.notificar("EMPRESTIMO", e);
        return e;
    }

    /**
     * Fluxo de devolução:
     *  1. Confere se o empréstimo ainda está ATIVO.
     *  2. RestClient → catálogo: devolve 1 exemplar.
     *  3. Marca como DEVOLVIDO e salva.
     *  4. RestClient → notificações: registra o agradecimento.
     */
    public Emprestimo devolver(Long id) {
        Emprestimo e = buscar(id);
        if (e.getStatus() == StatusEmprestimo.DEVOLVIDO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este empréstimo já foi devolvido");
        }

        catalogoClient.devolverExemplar(e.getLivroId());

        e.setStatus(StatusEmprestimo.DEVOLVIDO);
        e.setDataDevolucao(LocalDate.now());
        e = repository.save(e);

        notificacaoClient.notificar("DEVOLUCAO", e);
        return e;
    }
}
