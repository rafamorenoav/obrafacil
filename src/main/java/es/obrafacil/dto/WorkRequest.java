package es.obrafacil.dto;

import java.time.LocalDate;

import es.obrafacil.model.WorkStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos que envía la interfaz para crear o modificar una obra. */
public record WorkRequest(

        @NotBlank(message = "El nombre de la obra es obligatorio.")
        @Size(max = 255, message = "El nombre de la obra no puede superar los 255 caracteres.")
        String title,

        @NotNull(message = "Selecciona un cliente.")
        Long clientId,

        @Size(max = 255, message = "La descripción no puede superar los 255 caracteres.")
        String description,

        @Size(max = 255, message = "La dirección no puede superar los 255 caracteres.")
        String address,

        WorkStatus status,

        LocalDate startDate
) {
}
