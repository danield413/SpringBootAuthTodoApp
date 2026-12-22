package daniel.diaz.prueba.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import daniel.diaz.prueba.dto.TareaRequest;
import daniel.diaz.prueba.dto.TareaResponse;
import daniel.diaz.prueba.model.Prioridad;
import daniel.diaz.prueba.model.Tarea;
import daniel.diaz.prueba.model.Usuario;
import daniel.diaz.prueba.repository.TareaRepository;
import daniel.diaz.prueba.repository.UsuarioRepository;
import org.springframework.data.domain.Pageable;

@Service
public class TareaService {
    private final TareaRepository repositorio;
    private final UsuarioRepository usuarioRepositorio;

    public TareaService(TareaRepository repositorio, UsuarioRepository usuarioRepositorio) {
        this.repositorio = repositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    public Page<TareaResponse> listar(Boolean completada, Prioridad prioridad, Pageable pageable) {
        return repositorio.filtrar(completada, prioridad, pageable).map(TareaResponse::convertir);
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
        return repositorio.findById(id)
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

    // por usuarios

    public TareaResponse crearPara(Long usuarioId, TareaRequest datos) {
        Usuario usuario = buscarUsuario(usuarioId);
        Tarea tarea = new Tarea();
        tarea.setUsuario(usuario);
        return guardar(tarea, datos);
    }

    public List<TareaResponse> listarDe(Long usuarioId, Boolean completada) {
        buscarUsuario(usuarioId);
        if (completada == null) {
            return repositorio.findByUsuarioId(usuarioId).stream().map(TareaResponse::convertir).toList();
        }
        return repositorio.findByUsuarioIdAndCompletada(usuarioId, completada).stream().map(TareaResponse::convertir)
                .toList();
    }

    private Usuario buscarUsuario(Long id) {
        return usuarioRepositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }
}