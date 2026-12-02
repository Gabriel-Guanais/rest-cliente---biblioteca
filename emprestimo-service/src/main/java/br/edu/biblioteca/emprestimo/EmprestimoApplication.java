package br.edu.biblioteca.emprestimo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microsserviço de EMPRÉSTIMOS.
 * Responsabilidade: registrar empréstimos e devoluções de livros.
 * Conversa com os outros serviços por HTTP usando RestClient (comunicação SÍNCRONA):
 *  - catalogo-service:    tira / devolve um exemplar
 *  - notificacao-service: registra o aviso para o leitor
 * Porta: 8082
 */
@SpringBootApplication
public class EmprestimoApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmprestimoApplication.class, args);
    }
}
