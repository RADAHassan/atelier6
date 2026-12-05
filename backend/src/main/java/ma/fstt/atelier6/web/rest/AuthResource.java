package ma.fstt.atelier6.web.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import ma.fstt.atelier6.dto.AuthResponse;
import ma.fstt.atelier6.dto.LoginRequest;
import ma.fstt.atelier6.dto.RegisterRequest;
import ma.fstt.atelier6.dto.UserDto;
import ma.fstt.atelier6.services.AuthService;
import ma.fstt.atelier6.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Web service d'authentification (Jersey).
 * POST /api/auth/login, POST /api/auth/register, GET /api/auth/me
 */
@Component
@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserService userService;

    @POST
    @Path("/login")
    public AuthResponse login(@NotNull @Valid LoginRequest request) {
        return authService.login(request);
    }

    @POST
    @Path("/register")
    public Response register(@NotNull @Valid RegisterRequest request) {
        return Response.status(Response.Status.CREATED).entity(authService.register(request)).build();
    }

    @GET
    @Path("/me")
    public UserDto me(@Context SecurityContext securityContext) {
        return userService.findByUsername(securityContext.getUserPrincipal().getName());
    }
}
