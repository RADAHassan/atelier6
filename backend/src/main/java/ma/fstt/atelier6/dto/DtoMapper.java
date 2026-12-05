package ma.fstt.atelier6.dto;

import ma.fstt.atelier6.entities.Permission;
import ma.fstt.atelier6.entities.Role;
import ma.fstt.atelier6.entities.User;

import java.util.Comparator;
import java.util.List;

public final class DtoMapper {

    private DtoMapper() {
    }

    public static PermissionDto toDto(Permission p) {
        return new PermissionDto(p.getId(), p.getName(), p.getDescription());
    }

    public static RoleDto toDto(Role r) {
        List<PermissionDto> perms = r.getPermissions().stream()
                .sorted(Comparator.comparing(Permission::getName))
                .map(DtoMapper::toDto)
                .toList();
        return new RoleDto(r.getId(), r.getName(), r.getDescription(), perms);
    }

    public static UserDto toDto(User u) {
        List<RoleDto> roles = u.getRoles().stream()
                .sorted(Comparator.comparing(Role::getName))
                .map(DtoMapper::toDto)
                .toList();
        List<String> perms = u.getRoles().stream()
                .flatMap(r -> r.getPermissions().stream())
                .map(Permission::getName)
                .distinct()
                .sorted()
                .toList();
        return new UserDto(u.getId(), u.getUsername(), u.getEmail(), u.getFirstName(), u.getLastName(),
                u.isEnabled(), u.getCreatedAt() == null ? null : u.getCreatedAt().toString(), roles, perms);
    }
}
