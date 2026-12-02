package br.edu.biblioteca.emprestimo.repository;

import br.edu.biblioteca.emprestimo.model.Emprestimo;
import br.edu.biblioteca.emprestimo.model.StatusEmprestimo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    /** O Spring cria a consulta pelo nome do método: WHERE status = ? */
    List<Emprestimo> findByStatus(StatusEmprestimo status);
}
