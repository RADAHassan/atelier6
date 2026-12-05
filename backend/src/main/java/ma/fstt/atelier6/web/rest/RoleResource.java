package ma.fstt.atelier6.web.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ma.fstt.atelier6.dto.RoleDto;
import ma.fstt.atelier6.dto.RoleRequest;
import ma.fstt.atelier6.services.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * Web service de gestion des profils (roles) et de leurs droits.
 * Lecture : droit ROLES_READ ; ecriture : droit ROLES_WRITE (voir SecurityConfig).
 */
@Component
@Path("/roles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoleResource {

    @Autowired
    private RoleService roleService;

    @GET
    public List<RoleDto> findAll() {
        return roleService.findAll();
    }

    @GET
    @Path("/{id}")
    public RoleDto findById(@PathParam("id") Long id) {
        return roleService.findById(id);
    }

    @POST
    public Response create(@NotNull @Valid RoleRequest request) {
        return Response.status(Response.Status.CREATED).entity(roleService.create(request)).build();
    }

    @PUT
    @Path("/{id}")
    public RoleDto update(@PathParam("id") Long id, @NotNull @Valid RoleRequest request) {
        return roleService.update(id, request);
    }

    /** Remplace la liste des droits du profil. */
    @PUT
    @Path("/{id}/permissions")
    public RoleDto setPermissions(@PathParam("id") Long id, @NotNull Set<Long> permissionIds) {
        return roleService.setPermissions(id, permissionIds);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        roleService.delete(id);
        return Response.noContent().build();
    }
}
