package ma.fstt.atelier6.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Reponse JSON 401 quand la requete n'est pas authentifiee. */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException ex) throws IOException {
        JsonErrorWriter.write(response, 401, "Unauthorized", "Authentification requise (jeton JWT absent ou invalide)");
    }
}
