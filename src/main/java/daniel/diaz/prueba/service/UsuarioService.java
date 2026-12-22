package daniel.diaz.prueba.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import daniel.diaz.prueba.dto.UsuarioRequest;
import daniel.diaz.prueba.dto.UsuarioResponse;
import daniel.diaz.prueba.model.Usuario;
import daniel.diaz.prueba.repository.TareaRepository;
import daniel.diaz.prueba.repository.UsuarioRepository;

@Service
public class UsuarioService {
    private final UsuarioRepository repositorio;
    private final TareaRepository tareaRepositorio;

    public UsuarioService(UsuarioRepository repositorio, TareaRepository tareaRepositorio) {
        this.repositorio = repositorio;
        this.tareaRepositorio = tareaRepositorio;
    }

    public List<UsuarioResponse> listar() {
        return repositorio.findAll().stream().map(UsuarioResponse::convertir).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.convertir(buscar(id));
    }

    public UsuarioResponse crear(UsuarioRequest datos) {
        return guardar(new Usuario(), datos);
    }

    public UsuarioResponse actualizar(Long id, UsuarioRequest datos) {
        return guardar(buscar(id), datos);
    }

    public void borrar(Long id) {
        Usuario usuario = buscar(id);
        if (tareaRepositorio.existsByUsuarioId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "No se puede borrar un usuario que tiene tareas");
        }
        repositorio.delete(usuario);
    }

    public Usuario buscar(Long id) {
        return repositorio.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private UsuarioResponse guardar(Usuario usuario, UsuarioRequest datos) {
        usuario.setNombre(datos.nombre());
        return UsuarioResponse.convertir(repositorio.save(usuario));
    }
}