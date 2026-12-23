package daniel.diaz.prueba.service;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import daniel.diaz.prueba.dto.TareaRequest;
import daniel.diaz.prueba.dto.TareaResponse;
import daniel.diaz.prueba.model.Prioridad;
import daniel.diaz.prueba.model.Tarea;
import daniel.diaz.prueba.repository.TareaRepository;
import org.springframework.data.domain.Pageable;

@Service
public class TareaService {
    private final TareaRepository repositorio;
    private final UsuarioService usuarioService;

    public TareaService(TareaRepository repositorio, UsuarioService usuarioService) {
        this.repositorio = repositorio;
        this.usuarioService = usuarioService;
    }

    public Page<TareaResponse> listar(Long usuarioId, Boolean completada,
            Prioridad prioridad, Pageable pageable) {
        return repositorio.filtrar(usuarioId, completada, prioridad, pageable)
                .map(TareaResponse::convertir);
    }

    public TareaResponse obtener(Long usuarioId, Long id) {
        return TareaResponse.convertir(buscar(usuarioId, id));
    }

    public TareaResponse crear(Long usuarioId, TareaRequest datos) {
        Tarea tarea = new Tarea();
        tarea.setUsuario(usuarioService.buscar(usuarioId));
        return guardar(tarea, datos);
    }

    public TareaResponse actualizar(Long usuarioId, Long id, TareaRequest datos) {
        return guardar(buscar(usuarioId, id), datos);
    }

    public void borrar(Long usuarioId, Long id) {
        repositorio.delete(buscar(usuarioId, id));
    }

    private Tarea buscar(Long usuarioId, Long id) {
        return repositorio.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarea no encontrada"));
    }

    // Este método privado se encarga de guardar o actualizar una tarea en el
    // repositorio.
    /**
     * lo que hace: Guarda o actualiza una tarea en el repositorio
     */
    private TareaResponse guardar(Tarea tarea, TareaRequest datos) {
        tarea.setTitulo(datos.titulo());
        tarea.setCompletada(datos.completada());
        tarea.setPrioridad(datos.prioridad() == null ? Prioridad.MEDIA : datos.prioridad());
        tarea.setFechaLimite(datos.fechaLimite());
        return TareaResponse.convertir(repositorio.save(tarea));
    }
}