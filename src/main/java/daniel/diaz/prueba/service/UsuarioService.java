package daniel.diaz.prueba.service;

import java.util.List;

import org.springframework.stereotype.Service;

import daniel.diaz.prueba.dto.UsuarioRequest;
import daniel.diaz.prueba.dto.UsuarioResponse;
import daniel.diaz.prueba.exception.ApiException;
import daniel.diaz.prueba.exception.CodigoError;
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
            throw new ApiException(CodigoError.USUARIO_CON_TAREAS);
        }
        repositorio.delete(usuario);
    }

    public Usuario buscar(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new ApiException(CodigoError.USUARIO_NO_ENCONTRADO));
    }

    private UsuarioResponse guardar(Usuario usuario, UsuarioRequest datos) {
        usuario.setNombre(datos.nombre());
        return UsuarioResponse.convertir(repositorio.save(usuario));
    }
}