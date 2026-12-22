package daniel.diaz.prueba.repository;
import org.springframework.data.domain.Pageable;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import daniel.diaz.prueba.model.Prioridad;
import daniel.diaz.prueba.model.Tarea;

public interface TareaRepository extends JpaRepository<Tarea, Long> {
    List<Tarea> findByUsuarioId(Long usuarioId);
    List<Tarea> findByUsuarioIdAndCompletada(Long usuarioId, boolean completada);
    boolean existsByUsuarioId(Long usuarioId);
    Page<Tarea> findByCompletada(boolean completada, Pageable pageable);
    @Query("""
            select t from Tarea t
            where (:completada is null or t.completada = :completada)
            and (:prioridad is null or t.prioridad = :prioridad)
        """)
    Page<Tarea> filtrar(@Param("completada") Boolean completada,
                        @Param("prioridad") Prioridad prioridad,
                        Pageable pageable);
}