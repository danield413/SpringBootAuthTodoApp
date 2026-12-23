package daniel.diaz.prueba.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import daniel.diaz.prueba.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
}

// agrega este método en TareaRepository
