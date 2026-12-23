package daniel.diaz.prueba.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import daniel.diaz.prueba.dto.LoginRequest;
import daniel.diaz.prueba.dto.RegistroRequest;
import daniel.diaz.prueba.dto.TokenResponse;
import daniel.diaz.prueba.dto.UsuarioResponse;
import daniel.diaz.prueba.service.AuthService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registro(@Valid @RequestBody RegistroRequest datos) {
        return authService.registrar(datos);
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest datos) {
        return authService.login(datos);
    }
}