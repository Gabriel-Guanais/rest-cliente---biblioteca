package br.edu.biblioteca.notificacao.repository;

import br.edu.biblioteca.notificacao.model.Notificacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {

    List<Notificacao> findByEmailOrderByDataHoraDesc(String email);

    List<Notificacao> findAllByOrderByDataHoraDesc();
}
