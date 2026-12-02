package br.edu.biblioteca.emprestimo.client;

import br.edu.biblioteca.emprestimo.dto.NotificacaoRequest;
import br.edu.biblioteca.emprestimo.model.Emprestimo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Cliente HTTP do serviço de notificações (RestClient).
 * Faz POST /notificacoes para registrar o aviso ao leitor.
 */
@Component
public class NotificacaoClient {

    private static final Logger log = LoggerFactory.getLogger(NotificacaoClient.class);

    private final RestClient restClient;

    public NotificacaoClient(RestClient.Builder builder, @Value("${notificacao.url}") String notificacaoUrl) {
        this.restClient = builder.baseUrl(notificacaoUrl).build();
    }

    public void notificar(String tipo, Emprestimo e) {
        NotificacaoRequest corpo = new NotificacaoRequest(
                tipo,
                e.getId(),
                e.getTituloLivro(),
                e.getNomeLeitor(),
                e.getEmailLeitor(),
                e.getDataPrevistaDevolucao()
        );
        try {
            restClient.post()
                    .uri("/notificacoes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(corpo)
                    .retrieve()
                    .toBodilessEntity();
            log.info("[RestClient] Notificação {} enviada (empréstimo {})", tipo, e.getId());
        } catch (RestClientException ex) {
            // O aviso não é essencial: se o serviço de notificações estiver fora do ar,
            // o empréstimo continua valendo e só registramos o problema no log.
            log.warn("Não foi possível notificar o leitor (empréstimo {}): {}", e.getId(), ex.getMessage());
        }
    }
}
