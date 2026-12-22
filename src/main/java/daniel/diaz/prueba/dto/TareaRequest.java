package daniel.diaz.prueba.dto;

import java.time.LocalDate;

import daniel.diaz.prueba.model.Prioridad;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TareaRequest(
    @Schema(description = "Título de la tarea", example = "Entregar proyecto")
    @NotBlank(message = "El título es obligatorio")
    @Size(max = 100, message = "Máximo 100 caracteres")
    String titulo,
    @Schema(description = "Indica si la tarea está completada")
    boolean completada,
    @Schema(description = "Prioridad de la tarea")
    Prioridad prioridad,
    @FutureOrPresent(message = "La fecha límite no puede estar en el pasado")
    LocalDate fechaLimite
) {}