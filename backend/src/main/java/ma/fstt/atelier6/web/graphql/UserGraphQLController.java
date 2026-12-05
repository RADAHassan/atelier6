package ma.fstt.atelier6.web.graphql;

import ma.fstt.atelier6.dto.CreateUserInput;
import ma.fstt.atelier6.dto.UpdateUserInput;
import ma.fstt.atelier6.dto.UserDto;
import ma.fstt.atelier6.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import java.util.List;

/**
 * Gestion des utilisateurs avec GraphQL. Les droits sont verifies par Spring Security (@PreAuthorize).
 */
@Controller
public class UserGraphQLController {

    @Autowired
    private UserService userService;

    @QueryMapping
    @PreAuthorize("hasAuthority('USERS_READ')")
    public List<UserDto> users(@Argument String search) {
        return userService.findAll(search);
    }

    @QueryMapping
    @PreAuthorize("hasAuthority('USERS_READ')")
    public UserDto user(@Argument Long id) {
        return userService.findById(id);
    }

    @QueryMapping
    @PreAuthorize("isAuthenticated()")
    public UserDto me(Authentication authentication) {
        return userService.findByUsername(authentication.getName());
    }

    @MutationMapping
    @PreAuthorize("hasAuthority('USERS_WRITE')")
    public UserDto createUser(@Argument CreateUserInput input) {
        return userService.create(input);
    }

    @MutationMapping
    @PreAuthorize("hasAuthority('USERS_WRITE')")
    public UserDto updateUser(@Argument Long id, @Argument UpdateUserInput input) {
        return userService.update(id, input);
    }

    @MutationMapping
    @PreAuthorize("hasAuthority('USERS_WRITE')")
    public UserDto assignRoles(@Argument Long userId, @Argument List<Long> roleIds) {
        return userService.assignRoles(userId, roleIds);
    }

    @MutationMapping
    @PreAuthorize("hasAuthority('USERS_WRITE')")
    public UserDto setUserEnabled(@Argument Long id, @Argument boolean enabled) {
        return userService.setEnabled(id, enabled);
    }

    @MutationMapping
    @PreAuthorize("hasAuthority('USERS_DELETE')")
    public boolean deleteUser(@Argument Long id, Authentication authentication) {
        return userService.delete(id, authentication.getName());
    }

    @MutationMapping
    @PreAuthorize("isAuthenticated()")
    public boolean changePassword(@Argument String oldPassword, @Argument String newPassword,
                                  Authentication authentication) {
        userService.changePassword(authentication.getName(), oldPassword, newPassword);
        return true;
    }
}
