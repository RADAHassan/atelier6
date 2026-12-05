package ma.fstt.atelier6.services;

import ma.fstt.atelier6.dto.CreateUserInput;
import ma.fstt.atelier6.dto.RegisterRequest;
import ma.fstt.atelier6.dto.UpdateUserInput;
import ma.fstt.atelier6.dto.UserDto;

import java.util.List;

public interface UserService {
    List<UserDto> findAll(String search);
    UserDto findById(Long id);
    UserDto findByUsername(String username);
    UserDto register(RegisterRequest request);
    UserDto create(CreateUserInput input);
    UserDto update(Long id, UpdateUserInput input);
    UserDto assignRoles(Long id, List<Long> roleIds);
    UserDto setEnabled(Long id, boolean enabled);
    void changePassword(String username, String oldPassword, String newPassword);
    boolean delete(Long id, String currentUsername);
}
