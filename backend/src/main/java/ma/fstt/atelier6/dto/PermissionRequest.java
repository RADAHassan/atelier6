package ma.fstt.atelier6.dto;

import jakarta.validation.constraints.NotBlank;

public record PermissionRequest(@NotBlank String name, String description) {
}
