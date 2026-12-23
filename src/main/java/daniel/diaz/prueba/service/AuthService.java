package daniel.diaz.prueba.service;

import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import daniel.diaz.prueba.dto.LoginRequest;
import daniel.diaz.prueba.dto.RegistroRequest;
import daniel.diaz.prueba.dto.TokenResponse;
import daniel.diaz.prueba.dto.UsuarioResponse;
import daniel.diaz.prueba.model.Usuario;
import daniel.diaz.prueba.repository.UsuarioRepository;

@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final AuthenticationManager autenticador;
    private final TokenService tokenService;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder,
            AuthenticationManager autenticador, TokenService tokenService) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.autenticador = autenticador;
        this.tokenService = tokenService;
    }

    public static String normalizar(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public UsuarioResponse registrar(RegistroRequest datos) {
        String email = normalizar(datos.email());
        if (usuarios.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El email ya está registrado");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(datos.nombre());
        usuario.setEmail(email);
        usuario.setPasswordHash(encoder.encode(datos.password()));
        return UsuarioResponse.convertir(usuarios.save(usuario));
    }

    public TokenResponse login(LoginRequest datos) {
        String email = normalizar(datos.email());
        autenticador.authenticate(
                new UsernamePasswordAuthenticationToken(email, datos.password()));

        Usuario usuario = usuarios.findByEmail(email).orElseThrow();
        return new TokenResponse(tokenService.generar(usuario));
    }
}