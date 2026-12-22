package daniel.diaz.prueba.controller;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import daniel.diaz.prueba.dto.TareaRequest;
import daniel.diaz.prueba.dto.TareaResponse;
import daniel.diaz.prueba.model.Prioridad;
import daniel.diaz.prueba.service.TareaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Tareas", description = "Gestión de tareas")
@RestController
public class TareaController {

    private final TareaService tareaService;

    public TareaController(TareaService tareaService) {
        this.tareaService = tareaService;
    }


    @GetMapping("/tareas")
    @Operation(summary = "Lista tareas con filtros y paginación")
    public PagedModel<TareaResponse> listar(
            @RequestParam(required = false) Boolean completada,
            @RequestParam(required = false) Prioridad prioridad,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return new PagedModel<>(tareaService.listar(completada, prioridad, pageable));
    }

    @PostMapping("/tareas")
    public TareaResponse crear(@Valid @RequestBody TareaRequest datos) {
        return tareaService.crear(datos);
    }

    @GetMapping("/tareas/{id}")
    public TareaResponse obtener(@PathVariable Long id) {
        return tareaService.obtener(id);
    }

    @PutMapping("/tareas/{id}")
    public TareaResponse actualizar(@PathVariable Long id, @Valid @RequestBody TareaRequest datos) {
        return tareaService.actualizar(id, datos);
    }

    @DeleteMapping("/tareas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable Long id) {
        tareaService.borrar(id);
    }

    @PostMapping("/usuarios/{usuarioId}/tareas")
    public TareaResponse crearPara(@PathVariable Long usuarioId,
            @Valid @RequestBody TareaRequest datos) {
        return tareaService.crearPara(usuarioId, datos);
    }

    @GetMapping("/usuarios/{usuarioId}/tareas")
    public List<TareaResponse> listarDe(@PathVariable Long usuarioId,
            @RequestParam(required = false) Boolean completada) {
        return tareaService.listarDe(usuarioId, completada);
    }
}