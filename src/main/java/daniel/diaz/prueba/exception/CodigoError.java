package daniel.diaz.prueba.exception;

import org.springframework.http.HttpStatus;

public enum CodigoError {
    TAREA_NO_ENCONTRADA(HttpStatus.NOT_FOUND, "Tarea no encontrada"),
    USUARIO_NO_ENCONTRADO(HttpStatus.NOT_FOUND, "Usuario no encontrado"),
    EMAIL_DUPLICADO(HttpStatus.CONFLICT, "El email ya está registrado"),
    USUARIO_CON_TAREAS(HttpStatus.CONFLICT, "No se puede borrar un usuario que tiene tareas");

    private final HttpStatus status;
    private final String mensaje;

    CodigoError(HttpStatus status, String mensaje) {
        this.status = status;
        this.mensaje = mensaje;
    }

    public HttpStatus status() { return status; }
    public String mensaje() { return mensaje; }
}