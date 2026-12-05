package ma.fstt.atelier6.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Reponse JSON 403 quand l'utilisateur n'a pas le droit requis. */
@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException ex) throws IOException {
        JsonErrorWriter.write(response, 403, "Forbidden", "Vous n'avez pas les droits pour cette operation");
    }
}
