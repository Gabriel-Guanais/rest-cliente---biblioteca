package br.edu.biblioteca.catalogo.service;

import br.edu.biblioteca.catalogo.model.Livro;
import br.edu.biblioteca.catalogo.repository.LivroRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Regras de negócio do catálogo.
 * Usado pelo LivroController (requisições HTTP).
 */
@Service
public class LivroService {

    private final LivroRepository repository;

    public LivroService(LivroRepository repository) {
        this.repository = repository;
    }

    public List<Livro> listar() {
        return repository.findAll();
    }

    public Livro buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro " + id + " não encontrado"));
    }

    public Livro cadastrar(Livro livro) {
        if (livro.getTitulo() == null || livro.getTitulo().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O título é obrigatório");
        }
        if (livro.getQuantidadeTotal() == null || livro.getQuantidadeTotal() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A quantidade total deve ser pelo menos 1");
        }
        livro.setId(null);
        // Livro novo: todos os exemplares começam disponíveis
        livro.setQuantidadeDisponivel(livro.getQuantidadeTotal());
        return repository.save(livro);
    }

    public Livro atualizar(Long id, Livro dados) {
        Livro livro = buscar(id);
        if (dados.getTitulo() != null) livro.setTitulo(dados.getTitulo());
        if (dados.getAutor() != null) livro.setAutor(dados.getAutor());
        if (dados.getQuantidadeTotal() != null) {
            // Ajusta o disponível pela diferença (ex.: comprou mais 2 exemplares → +2 disponíveis)
            int diferenca = dados.getQuantidadeTotal() - livro.getQuantidadeTotal();
            livro.setQuantidadeTotal(dados.getQuantidadeTotal());
            livro.setQuantidadeDisponivel(Math.max(0, livro.getQuantidadeDisponivel() + diferenca));
        }
        return repository.save(livro);
    }

    public void remover(Long id) {
        Livro livro = buscar(id);
        repository.delete(livro);
    }

    /**
     * Chamado pelo emprestimo-service (RestClient) quando alguém pega o livro:
     * tira um exemplar da prateleira. Sem exemplar → erro 409.
     */
    @Transactional
    public Livro retirarExemplar(Long livroId) {
        Livro livro = buscar(livroId);
        if (livro.getQuantidadeDisponivel() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Não há exemplares disponíveis de '" + livro.getTitulo() + "'");
        }
        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() - 1);
        return repository.save(livro);
    }

    /** Chamado pelo emprestimo-service (RestClient) na devolução: devolve o exemplar à prateleira. */
    @Transactional
    public Livro devolverExemplar(Long livroId) {
        Livro livro = buscar(livroId);
        if (livro.getQuantidadeDisponivel() < livro.getQuantidadeTotal()) {
            livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() + 1);
        }
        return repository.save(livro);
    }
}
