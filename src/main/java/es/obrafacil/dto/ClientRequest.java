package es.obrafacil.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos que envía la interfaz para crear o modificar un cliente. */
public record ClientRequest(

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres.")
        String name,

        @NotBlank(message = "El email es obligatorio.")
        @Email(message = "El email no tiene un formato válido.")
        @Size(max = 255, message = "El email es demasiado largo.")
        String email,

        @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres.")
        @Pattern(regexp = "^$|^[+0-9 ()-]{6,20}$",
                 message = "El teléfono solo puede contener números, espacios y los símbolos + - ( ).")
        String phone,

        @Size(max = 255, message = "La dirección no puede superar los 255 caracteres.")
        String address
) {
}
