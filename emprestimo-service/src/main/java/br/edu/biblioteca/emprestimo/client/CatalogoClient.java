package br.edu.biblioteca.emprestimo.client;

import br.edu.biblioteca.emprestimo.dto.LivroDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

/**
 * Cliente HTTP do catálogo (RestClient).
 * Faz a chamada e ESPERA a resposta (comunicação síncrona).
 */
@Component
public class CatalogoClient {

    private final RestClient restClient;

    public CatalogoClient(RestClient.Builder builder, @Value("${catalogo.url}") String catalogoUrl) {
        this.restClient = builder.baseUrl(catalogoUrl).build();
    }

    /** POST /livros/{id}/retirada → o catálogo tira 1 exemplar e devolve o livro. */
    public LivroDTO retirarExemplar(Long livroId) {
        return chamar("/livros/{id}/retirada", livroId);
    }

    /** POST /livros/{id}/devolucao → o catálogo devolve 1 exemplar à prateleira. */
    public LivroDTO devolverExemplar(Long livroId) {
        return chamar("/livros/{id}/devolucao", livroId);
    }

    private LivroDTO chamar(String caminho, Long livroId) {
        try {
            return restClient.post()
                    .uri(caminho, livroId)
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (request, response) -> {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                                "Livro " + livroId + " não existe no catálogo");
                    })
                    .onStatus(status -> status.value() == 409, (request, response) -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT,
                                "Não há exemplares disponíveis do livro " + livroId);
                    })
                    .body(LivroDTO.class);
        } catch (ResourceAccessException e) {
            // O catálogo está fora do ar
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Serviço de catálogo indisponível. Tente novamente.");
        }
    }
}
