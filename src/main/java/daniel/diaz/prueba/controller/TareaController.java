package daniel.diaz.prueba.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import daniel.diaz.prueba.dto.TareaRequest;
import daniel.diaz.prueba.dto.TareaResponse;
import daniel.diaz.prueba.model.Prioridad;
import daniel.diaz.prueba.security.UsuarioActual;
import daniel.diaz.prueba.service.TareaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Tareas", description = "Tareas del usuario autenticado")
@RestController
@RequestMapping("/tareas")
public class TareaController {

    private final TareaService tareaService;

    public TareaController(TareaService tareaService) {
        this.tareaService = tareaService;
    }

    @GetMapping
    public PagedModel<TareaResponse> listar(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) Boolean completada,
            @RequestParam(required = false) Prioridad prioridad,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return new PagedModel<>(tareaService.listar(
                UsuarioActual.id(jwt), completada, prioridad, pageable));
    }

    @PostMapping
    public TareaResponse crear(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody TareaRequest datos) {
        return tareaService.crear(UsuarioActual.id(jwt), datos);
    }

    @GetMapping("/{id}")
    public TareaResponse obtener(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return tareaService.obtener(UsuarioActual.id(jwt), id);
    }

    @PutMapping("/{id}")
    public TareaResponse actualizar(@AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id, @Valid @RequestBody TareaRequest datos) {
        return tareaService.actualizar(UsuarioActual.id(jwt), id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        tareaService.borrar(UsuarioActual.id(jwt), id);
    }
}