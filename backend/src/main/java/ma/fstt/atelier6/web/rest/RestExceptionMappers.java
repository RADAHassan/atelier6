package ma.fstt.atelier6.web.rest;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import ma.fstt.atelier6.exceptions.BusinessException;
import ma.fstt.atelier6.exceptions.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;

import java.util.stream.Collectors;

/** Conversion des exceptions en reponses JSON pour les ressources Jersey. */
public final class RestExceptionMappers {

    private RestExceptionMappers() {
    }

    static Response json(int status, String error, String message) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(ErrorResponse.of(status, error, message))
                .build();
    }

    @Provider
    public static class BusinessExceptionMapper implements ExceptionMapper<BusinessException> {
        public Response toResponse(BusinessException e) {
            return json(400, "Bad Request", e.getMessage());
        }
    }

    @Provider
    public static class NotFoundExceptionMapper implements ExceptionMapper<ResourceNotFoundException> {
        public Response toResponse(ResourceNotFoundException e) {
            return json(404, "Not Found", e.getMessage());
        }
    }

    @Provider
    public static class AuthenticationExceptionMapper implements ExceptionMapper<AuthenticationException> {
        public Response toResponse(AuthenticationException e) {
            String msg = e instanceof DisabledException ? "Compte desactive" : "Identifiants incorrects";
            return json(401, "Unauthorized", msg);
        }
    }

    @Provider
    public static class AccessDeniedExceptionMapper implements ExceptionMapper<AccessDeniedException> {
        public Response toResponse(AccessDeniedException e) {
            return json(403, "Forbidden", "Vous n'avez pas les droits pour cette operation");
        }
    }

    @Provider
    public static class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {
        public Response toResponse(ConstraintViolationException e) {
            String msg = e.getConstraintViolations().stream()
                    .map(v -> {
                        String path = v.getPropertyPath().toString();
                        return path.substring(path.lastIndexOf('.') + 1) + " : " + v.getMessage();
                    })
                    .collect(Collectors.joining(", "));
            return json(400, "Bad Request", msg);
        }
    }

    @Provider
    public static class GenericExceptionMapper implements ExceptionMapper<Exception> {
        private static final Logger log = LoggerFactory.getLogger(GenericExceptionMapper.class);

        public Response toResponse(Exception e) {
            if (e instanceof WebApplicationException wae) {
                Response r = wae.getResponse();
                return json(r.getStatus(), r.getStatusInfo().getReasonPhrase(), e.getMessage());
            }
            log.error("Erreur inattendue", e);
            return json(500, "Internal Server Error", "Erreur interne du serveur");
        }
    }
}
