package br.edu.biblioteca.emprestimo.dto;

/**
 * Corpo (JSON) do POST /emprestimos.
 * Exemplo: { "livroId": 1, "nomeLeitor": "Maria", "emailLeitor": "maria@email.com" }
 */
public record NovoEmprestimoRequest(
        Long livroId,
        String nomeLeitor,
        String emailLeitor
) {
}
