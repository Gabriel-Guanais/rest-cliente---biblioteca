package br.edu.biblioteca.emprestimo.dto;

/**
 * Dados do livro que o catalogo-service devolve em GET /livros/{id}.
 */
public record LivroDTO(
        Long id,
        String titulo,
        String autor,
        Integer quantidadeTotal,
        Integer quantidadeDisponivel
) {
}
