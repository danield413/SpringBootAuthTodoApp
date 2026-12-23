package daniel.diaz.prueba.exception;

import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

public class ApiException extends ErrorResponseException {

    public ApiException(CodigoError codigo) {
        super(codigo.status(),
                ProblemDetail.forStatusAndDetail(codigo.status(), codigo.mensaje()),
                null);
        getBody().setProperty("codigo", codigo.name());
    }
}
