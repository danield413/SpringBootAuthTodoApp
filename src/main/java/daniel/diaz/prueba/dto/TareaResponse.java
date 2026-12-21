package daniel.diaz.prueba.dto;

import daniel.diaz.prueba.model.Tarea;

public record TareaResponse(Long id, String titulo, boolean completada) {

    public static TareaResponse convertir(Tarea t) {
        return new TareaResponse(t.getId(), t.getTitulo(), t.isCompletada());
    }
}