package daniel.diaz.prueba.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import daniel.diaz.prueba.dto.TareaRequest;
import daniel.diaz.prueba.dto.TareaResponse;
import daniel.diaz.prueba.service.TareaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/tareas")
public class TareaController {


    private final TareaService servicio;

    public TareaController(TareaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<TareaResponse> listar() {
        return servicio.listar();
    }

    @PostMapping
    public TareaResponse crear(@Valid @RequestBody TareaRequest tarea) {
        return servicio.crear(tarea);
    }

     @GetMapping("/{indice}")
    public TareaResponse obtener(@PathVariable long indice) {
        return servicio.obtener(indice);
    }

    @DeleteMapping("/{indice}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable long indice) {
        servicio.borrar(indice);
    }

    @PutMapping("/{indice}")
    public TareaResponse actualizar(@PathVariable long indice, @RequestBody TareaRequest tarea) {
        return servicio.actualizar(indice, tarea);
    }
}