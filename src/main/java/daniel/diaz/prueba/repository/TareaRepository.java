package daniel.diaz.prueba.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import daniel.diaz.prueba.model.Tarea;

public interface TareaRepository extends JpaRepository<Tarea, Long> {}