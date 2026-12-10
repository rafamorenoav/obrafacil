package es.obrafacil.dto;

import java.time.LocalDate;

import es.obrafacil.model.Work;
import es.obrafacil.model.WorkStatus;

/** Datos de una obra que devuelve la API, con el resumen de su cliente. */
public record WorkResponse(Long id, String title, String description, String address,
                           WorkStatus status, LocalDate startDate,
                           Long clientId, String clientName) {

    public static WorkResponse from(Work work) {
        return new WorkResponse(work.getId(), work.getTitle(), work.getDescription(),
                work.getAddress(), work.getStatus(), work.getStartDate(),
                work.getClient().getId(), work.getClient().getName());
    }
}
