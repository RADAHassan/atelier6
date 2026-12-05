package ma.fstt.atelier6.services;

import ma.fstt.atelier6.dto.AuthResponse;
import ma.fstt.atelier6.dto.LoginRequest;
import ma.fstt.atelier6.dto.RegisterRequest;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    AuthResponse register(RegisterRequest request);
}
