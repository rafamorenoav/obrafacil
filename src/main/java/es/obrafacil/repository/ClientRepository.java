package es.obrafacil.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import es.obrafacil.model.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {

    List<Client> findAllByOrderByNameAsc();

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
