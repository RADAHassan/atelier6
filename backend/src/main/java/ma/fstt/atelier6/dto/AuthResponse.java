package ma.fstt.atelier6.dto;

public record AuthResponse(String token, String tokenType, long expiresIn, UserDto user) {
}
