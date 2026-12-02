package br.edu.biblioteca.notificacao.dto;

import java.time.LocalDate;

/**
 * Corpo (JSON) do POST /notificacoes, enviado pelo emprestimo-service.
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
