package br.edu.biblioteca.notificacao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microsserviço de NOTIFICAÇÕES.
 * Responsabilidade: gerar e guardar os avisos enviados aos leitores
 * (confirmação de empréstimo com prazo de devolução e agradecimento pela devolução).
 * O emprestimo-service chama POST /notificacoes via RestClient.
 * Porta: 8083
 */
@SpringBootApplication
public class NotificacaoApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificacaoApplication.class, args);
    }
}
