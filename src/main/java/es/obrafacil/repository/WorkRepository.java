package es.obrafacil.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import es.obrafacil.model.Work;
import es.obrafacil.model.WorkStatus;

public interface WorkRepository extends JpaRepository<Work, Long> {

    List<Work> findAllByOrderByIdDesc();

    List<Work> findByStatusOrderByIdDesc(WorkStatus status);

    long countByClientId(Long clientId);
}
