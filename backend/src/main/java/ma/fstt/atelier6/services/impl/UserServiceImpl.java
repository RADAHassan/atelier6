package ma.fstt.atelier6.services.impl;

import ma.fstt.atelier6.dto.*;
import ma.fstt.atelier6.entities.Role;
import ma.fstt.atelier6.entities.User;
import ma.fstt.atelier6.exceptions.BusinessException;
import ma.fstt.atelier6.exceptions.ResourceNotFoundException;
import ma.fstt.atelier6.repositories.RoleRepository;
import ma.fstt.atelier6.repositories.UserRepository;
import ma.fstt.atelier6.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    public static final String DEFAULT_ROLE = "USER";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> findAll(String search) {
        List<User> users = StringUtils.hasText(search)
                ? userRepository.search(search.trim())
                : userRepository.findAll(Sort.by("id"));
        return users.stream().map(DtoMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto findById(Long id) {
        return DtoMapper.toDto(get(id));
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto findByUsername(String username) {
        return DtoMapper.toDto(userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + username)));
    }

    @Override
    public UserDto register(RegisterRequest request) {
        checkUnique(request.username(), request.email());
        Role defaultRole = roleRepository.findByName(DEFAULT_ROLE)
                .orElseThrow(() -> new BusinessException("Le role par defaut " + DEFAULT_ROLE + " n'existe pas"));
        User user = User.builder()
                .username(request.username().trim())
                .email(request.email().trim())
                .password(passwordEncoder.encode(request.password()))
                .firstName(request.firstName())
                .lastName(request.lastName())
                .enabled(true)
                .roles(new HashSet<>(Set.of(defaultRole)))
                .build();
        return DtoMapper.toDto(userRepository.save(user));
    }

    @Override
    public UserDto create(CreateUserInput input) {
        if (!StringUtils.hasText(input.username()) || !StringUtils.hasText(input.email())
                || !StringUtils.hasText(input.password())) {
            throw new BusinessException("username, email et password sont obligatoires");
        }
        if (input.password().length() < 6) {
            throw new BusinessException("Le mot de passe doit contenir au moins 6 caracteres");
        }
        checkUnique(input.username(), input.email());
        Set<Role> roles = (input.roleIds() == null || input.roleIds().isEmpty())
                ? roleRepository.findByName(DEFAULT_ROLE).map(r -> new HashSet<>(Set.of(r))).orElseGet(HashSet::new)
                : loadRoles(input.roleIds());
        User user = User.builder()
                .username(input.username().trim())
                .email(input.email().trim())
                .password(passwordEncoder.encode(input.password()))
                .firstName(input.firstName())
                .lastName(input.lastName())
                .enabled(input.enabled() == null || input.enabled())
                .roles(roles)
                .build();
        return DtoMapper.toDto(userRepository.save(user));
    }

    @Override
    public UserDto update(Long id, UpdateUserInput input) {
        User user = get(id);
        if (StringUtils.hasText(input.email()) && !input.email().equalsIgnoreCase(user.getEmail())) {
            if (userRepository.existsByEmail(input.email().trim())) {
                throw new BusinessException("Cet email est deja utilise");
            }
            user.setEmail(input.email().trim());
        }
        if (StringUtils.hasText(input.password())) {
            if (input.password().length() < 6) {
                throw new BusinessException("Le mot de passe doit contenir au moins 6 caracteres");
            }
            user.setPassword(passwordEncoder.encode(input.password()));
        }
        if (input.firstName() != null) user.setFirstName(input.firstName());
        if (input.lastName() != null) user.setLastName(input.lastName());
        if (input.enabled() != null) user.setEnabled(input.enabled());
        if (input.roleIds() != null) user.setRoles(loadRoles(input.roleIds()));
        return DtoMapper.toDto(user);
    }

    @Override
    public UserDto assignRoles(Long id, List<Long> roleIds) {
        User user = get(id);
        user.setRoles(loadRoles(roleIds));
        return DtoMapper.toDto(user);
    }

    @Override
    public UserDto setEnabled(Long id, boolean enabled) {
        User user = get(id);
        user.setEnabled(enabled);
        return DtoMapper.toDto(user);
    }

    @Override
    public void changePassword(String username, String oldPassword, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + username));
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("Ancien mot de passe incorrect");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException("Le mot de passe doit contenir au moins 6 caracteres");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
    }

    @Override
    public boolean delete(Long id, String currentUsername) {
        User user = get(id);
        if (user.getUsername().equals(currentUsername)) {
            throw new BusinessException("Vous ne pouvez pas supprimer votre propre compte");
        }
        userRepository.delete(user);
        return true;
    }

    private User get(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable : " + id));
    }

    private void checkUnique(String username, String email) {
        if (userRepository.existsByUsername(username.trim())) {
            throw new BusinessException("Ce nom d'utilisateur est deja utilise");
        }
        if (userRepository.existsByEmail(email.trim())) {
            throw new BusinessException("Cet email est deja utilise");
        }
    }

    private Set<Role> loadRoles(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        Set<Long> unique = new HashSet<>(ids);
        List<Role> found = roleRepository.findAllById(unique);
        if (found.size() != unique.size()) {
            throw new ResourceNotFoundException("Un ou plusieurs roles sont introuvables");
        }
        return new HashSet<>(found);
    }
}
