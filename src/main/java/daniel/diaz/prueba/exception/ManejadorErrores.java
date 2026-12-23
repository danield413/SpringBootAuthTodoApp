package daniel.diaz.prueba.exception;

import java.time.Instant;
import java.util.List;

import org.jboss.logging.MDC;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import daniel.diaz.prueba.config.TraceIdFilter;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class ManejadorErrores extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ManejadorErrores.class);

    public record ErrorCampo(String campo, String mensaje) {}

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        List<ErrorCampo> errores = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new ErrorCampo(e.getField(), e.getDefaultMessage()))
                .toList();

        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "La petición tiene campos inválidos");
        pd.setProperty("codigo", "VALIDACION");
        pd.setProperty("errores", errores);
        return handleExceptionInternal(ex, pd, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "El cuerpo no es un JSON válido o tiene valores incorrectos");
        pd.setProperty("codigo", "JSON_INVALIDO");
        return handleExceptionInternal(ex, pd, headers, status, request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> credenciales(AuthenticationException ex, WebRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
        pd.setProperty("codigo", "CREDENCIALES_INVALIDAS");
        return handleExceptionInternal(ex, pd, new HttpHeaders(), HttpStatus.UNAUTHORIZED, request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> accesoDenegado(AccessDeniedException ex, WebRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN, "No tienes permiso para esta operación");
        pd.setProperty("codigo", "ACCESO_DENEGADO");
        return handleExceptionInternal(ex, pd, new HttpHeaders(), HttpStatus.FORBIDDEN, request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> integridad(DataIntegrityViolationException ex, WebRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, "La operación entra en conflicto con datos existentes");
        pd.setProperty("codigo", "CONFLICTO_DATOS");
        return handleExceptionInternal(ex, pd, new HttpHeaders(), HttpStatus.CONFLICT, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> inesperado(Exception ex, WebRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno. Indica el traceId al reportarlo");
        pd.setProperty("codigo", "ERROR_INTERNO");
        return handleExceptionInternal(ex, pd, new HttpHeaders(),
                HttpStatus.INTERNAL_SERVER_ERROR, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ResponseEntity<Object> respuesta =
                super.handleExceptionInternal(ex, body, headers, status, request);

        if (respuesta != null && respuesta.getBody() instanceof ProblemDetail pd) {
            pd.setProperty("traceId", MDC.get(TraceIdFilter.MDC_KEY));
            pd.setProperty("timestamp", Instant.now().toString());
            if (pd.getProperties() == null || !pd.getProperties().containsKey("codigo")) {
                pd.setProperty("codigo", "HTTP_" + pd.getStatus());
            }
            registrar(ex, pd, status, request);
        }
        return respuesta;
    }

    private void registrar(Exception ex, ProblemDetail pd, HttpStatusCode status,
            WebRequest request) {
        String peticion = (request instanceof ServletWebRequest sw)
                ? sw.getRequest().getMethod() + " " + sw.getRequest().getRequestURI()
                : "";
        Object codigo = pd.getProperties().get("codigo");

        if (status.is5xxServerError()) {
            log.error("{} -> {} [{}]", peticion, status.value(), codigo, ex);
        } else {
            String causa = (ex instanceof ApiException)
                    ? ""
                    : " (" + NestedExceptionUtils.getMostSpecificCause(ex).getMessage() + ")";
            log.warn("{} -> {} [{}]: {}{}", peticion, status.value(), codigo, pd.getDetail(), causa);
        }
    }
}