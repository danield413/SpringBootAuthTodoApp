package daniel.diaz.prueba.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import daniel.diaz.prueba.model.Prioridad;
import daniel.diaz.prueba.model.Tarea;

public record TareaResponse(Long id, String titulo, boolean completada,
        Prioridad prioridad, LocalDate fechaLimite, LocalDateTime fechaCreacion) {

    public static TareaResponse convertir(Tarea t) {
        return new TareaResponse(t.getId(), t.getTitulo(), t.isCompletada(),
                t.getPrioridad(), t.getFechaLimite(), t.getFechaCreacion());
    }
}