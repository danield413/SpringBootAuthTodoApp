package daniel.diaz.prueba.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
public class Tarea {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(max = 100, message = "El título no puede tener más de 100 caracteres")
    @NotBlank(message = "El título es obligatorio")
    private String titulo;

    private boolean completada;

    @Enumerated(EnumType.STRING)
    private Prioridad prioridad;

    private LocalDate fechaLimite;

    @Column(updatable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    void alCrear() {
        fechaCreacion = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public boolean isCompletada() { return completada; }
    public void setCompletada(boolean completada) { this.completada = completada; }
    public Prioridad getPrioridad() { return prioridad; }
    public void setPrioridad(Prioridad prioridad) { this.prioridad = prioridad; }
    public LocalDate getFechaLimite() { return fechaLimite; }
    public void setFechaLimite(LocalDate fechaLimite) { this.fechaLimite = fechaLimite; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    // Relaciones
    @ManyToOne(optional = false)
    private Usuario usuario;

    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}