package daniel.diaz.prueba.security;

import org.springframework.security.oauth2.jwt.Jwt;

public final class UsuarioActual {

    private UsuarioActual() {}

    public static Long id(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}