package daniel.diaz.prueba.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import daniel.diaz.prueba.model.Tarea;
import daniel.diaz.prueba.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
}

// agrega este método en TareaRepository
