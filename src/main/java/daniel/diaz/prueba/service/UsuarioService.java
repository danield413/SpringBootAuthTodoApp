package daniel.diaz.prueba.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import daniel.diaz.prueba.model.Usuario;
import daniel.diaz.prueba.repository.UsuarioRepository;

@Service
public class UsuarioService {
    private final UsuarioRepository repositorio;

    public UsuarioService(UsuarioRepository repositorio) {
        this.repositorio = repositorio;
    }

    public Usuario crear(Usuario usuario) {
        usuario.setId(null);
        return repositorio.save(usuario);
    }

    public Usuario buscar(Long id) {
        return repositorio.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public Usuario actualizar(Long id, Usuario datos) {
        Usuario usuario = buscar(id);
        usuario.setNombre(datos.getNombre());
        return repositorio.save(usuario);
    }
}
