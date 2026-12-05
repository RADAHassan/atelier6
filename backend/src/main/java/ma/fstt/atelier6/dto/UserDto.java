package ma.fstt.atelier6.dto;

import java.util.List;

public record UserDto(Long id,
                      String username,
                      String email,
                      String firstName,
                      String lastName,
                      boolean enabled,
                      String createdAt,
                      List<RoleDto> roles,
                      List<String> permissions) {
}
