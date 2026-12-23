package daniel.diaz.prueba.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import daniel.diaz.prueba.dto.UsuarioRequest;
import daniel.diaz.prueba.dto.UsuarioResponse;
import daniel.diaz.prueba.security.UsuarioActual;
import daniel.diaz.prueba.service.UsuarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Usuarios", description = "Perfil del usuario autenticado")
@RestController
@RequestMapping("/usuarios/me")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public UsuarioResponse perfil(@AuthenticationPrincipal Jwt jwt) {
        return usuarioService.obtener(UsuarioActual.id(jwt));
    }

    @PutMapping
    public UsuarioResponse actualizar(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UsuarioRequest datos) {
        return usuarioService.actualizar(UsuarioActual.id(jwt), datos);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@AuthenticationPrincipal Jwt jwt) {
        usuarioService.borrar(UsuarioActual.id(jwt));
    }
}