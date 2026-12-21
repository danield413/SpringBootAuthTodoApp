package daniel.diaz.prueba.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import daniel.diaz.prueba.model.Tarea;

public interface TareaRepository extends JpaRepository<Tarea, Long> {
    List<Tarea> findByCompletada(boolean completada);
    List<Tarea> findByUsuarioId(Long usuarioId);
    List<Tarea> findByUsuarioIdAndCompletada(Long usuarioId, boolean completada);
}