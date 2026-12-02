package br.edu.biblioteca.catalogo.config;

import br.edu.biblioteca.catalogo.model.Livro;
import br.edu.biblioteca.catalogo.repository.LivroRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Cadastra alguns livros na primeira vez que o serviço sobe (banco vazio),
 * para a demonstração já começar com dados.
 */
@Component
public class DadosIniciais implements CommandLineRunner {

    private final LivroRepository repository;

    public DadosIniciais(LivroRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.save(new Livro("Dom Casmurro", "Machado de Assis", 3));
            repository.save(new Livro("O Cortiço", "Aluísio Azevedo", 2));
            repository.save(new Livro("Código Limpo", "Robert C. Martin", 1));
            repository.save(new Livro("Arquitetura Limpa", "Robert C. Martin", 2));
        }
    }
}
