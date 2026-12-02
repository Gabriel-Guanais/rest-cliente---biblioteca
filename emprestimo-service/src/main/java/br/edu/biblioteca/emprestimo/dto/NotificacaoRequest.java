package br.edu.biblioteca.emprestimo.dto;

import java.time.LocalDate;

/**
 * JSON enviado para POST /notificacoes no notificacao-service.
 * tipo = "EMPRESTIMO" ou "DEVOLUCAO"
 */
public record NotificacaoRequest(
        String tipo,
        Long emprestimoId,
        String tituloLivro,
        String nomeLeitor,
        String emailLeitor,
        LocalDate dataPrevistaDevolucao
) {
}
