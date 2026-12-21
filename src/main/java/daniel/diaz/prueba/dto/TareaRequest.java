package daniel.diaz.prueba.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TareaRequest(
    @NotBlank(message = "El título es obligatorio")
    @Size(max = 100, message = "Máximo 100 caracteres")
    String titulo,
    boolean completada
) {}