package ma.fstt.atelier6.web.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ma.fstt.atelier6.dto.PermissionDto;
import ma.fstt.atelier6.dto.PermissionRequest;
import ma.fstt.atelier6.services.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Web service de gestion des droits (permissions).
 * Lecture : droit PERMISSIONS_READ ; ecriture : droit PERMISSIONS_WRITE (voir SecurityConfig).
 */
@Component
@Path("/permissions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PermissionResource {

    @Autowired
    private PermissionService permissionService;

    @GET
    public List<PermissionDto> findAll() {
        return permissionService.findAll();
    }

    @GET
    @Path("/{id}")
    public PermissionDto findById(@PathParam("id") Long id) {
        return permissionService.findById(id);
    }

    @POST
    public Response create(@NotNull @Valid PermissionRequest request) {
        return Response.status(Response.Status.CREATED).entity(permissionService.create(request)).build();
    }

    @PUT
    @Path("/{id}")
    public PermissionDto update(@PathParam("id") Long id, @NotNull @Valid PermissionRequest request) {
        return permissionService.update(id, request);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        permissionService.delete(id);
        return Response.noContent().build();
    }
}
