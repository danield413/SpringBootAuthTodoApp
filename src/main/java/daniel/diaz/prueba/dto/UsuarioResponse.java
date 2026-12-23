package daniel.diaz.prueba.dto;

import daniel.diaz.prueba.model.Usuario;

public record UsuarioResponse(Long id, String nombre, String email) {

    public static UsuarioResponse convertir(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail());
    }
}