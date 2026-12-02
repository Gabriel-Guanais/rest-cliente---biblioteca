package br.edu.biblioteca.catalogo.repository;

import br.edu.biblioteca.catalogo.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * O Spring Data cria sozinho os métodos save, findById, findAll, deleteById...
 */
public interface LivroRepository extends JpaRepository<Livro, Long> {
}
