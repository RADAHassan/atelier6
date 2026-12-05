package ma.fstt.atelier6.web.rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import ma.fstt.atelier6.dto.UserDto;
import ma.fstt.atelier6.services.PermissionService;
import ma.fstt.atelier6.services.RoleService;
import ma.fstt.atelier6.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/** Statistiques pour le tableau de bord (roles ADMIN / MANAGER). */
@Component
@Path("/stats")
@Produces(MediaType.APPLICATION_JSON)
public class StatsResource {

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private PermissionService permissionService;

    @GET
    public Map<String, Long> stats() {
        List<UserDto> users = userService.findAll(null);
        long enabled = users.stream().filter(UserDto::enabled).count();
        return Map.of(
                "users", (long) users.size(),
                "enabledUsers", enabled,
                "disabledUsers", users.size() - enabled,
                "roles", (long) roleService.findAll().size(),
                "permissions", (long) permissionService.findAll().size());
    }
}
