package daniel.diaz.prueba.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import daniel.diaz.prueba.dto.TareaRequest;
import daniel.diaz.prueba.dto.TareaResponse;
import daniel.diaz.prueba.model.Tarea;
import daniel.diaz.prueba.repository.TareaRepository;

@Service
public class TareaService {
    private final TareaRepository repositorio;

    public TareaService(TareaRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<TareaResponse> listar() {
        return repositorio.findAll().stream().map(TareaResponse::convertir).toList();
    }

    public TareaResponse obtener(Long id) {
        return TareaResponse.convertir(buscar(id));
    }

    public TareaResponse crear(TareaRequest datos) {
        return guardar(new Tarea(), datos);
    }

    public TareaResponse actualizar(Long id, TareaRequest datos) {
        return guardar(buscar(id), datos);
    }

    public void borrar(Long id) {
        repositorio.delete(buscar(id));
    }

    private Tarea buscar(Long id) {
        return repositorio.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarea no encontrada"));
    }

    // Este método privado se encarga de guardar o actualizar una tarea en el repositorio.
    /**
     lo que hace: Guarda o actualiza una tarea en el repositorio
     */
    private TareaResponse guardar(Tarea tarea, TareaRequest datos) {
        tarea.setTitulo(datos.titulo());
        tarea.setCompletada(datos.completada());
        return TareaResponse.convertir(repositorio.save(tarea));
    }
}