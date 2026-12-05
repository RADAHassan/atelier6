package ma.fstt.atelier6.services.impl;

import ma.fstt.atelier6.dto.AuthResponse;
import ma.fstt.atelier6.dto.LoginRequest;
import ma.fstt.atelier6.dto.RegisterRequest;
import ma.fstt.atelier6.dto.UserDto;
import ma.fstt.atelier6.security.JwtService;
import ma.fstt.atelier6.services.AuthService;
import ma.fstt.atelier6.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserService userService;

    @Override
    public AuthResponse login(LoginRequest request) {
        // leve BadCredentialsException / DisabledException en cas d'echec
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        UserDetails principal = (UserDetails) auth.getPrincipal();
        String token = jwtService.generateToken(principal);
        UserDto user = userService.findByUsername(principal.getUsername());
        return new AuthResponse(token, "Bearer", jwtService.getExpirationSeconds(), user);
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        userService.register(request);
        return login(new LoginRequest(request.username(), request.password()));
    }
}
