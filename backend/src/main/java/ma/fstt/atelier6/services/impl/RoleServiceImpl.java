package ma.fstt.atelier6.services.impl;

import ma.fstt.atelier6.dto.DtoMapper;
import ma.fstt.atelier6.dto.RoleDto;
import ma.fstt.atelier6.dto.RoleRequest;
import ma.fstt.atelier6.entities.Permission;
import ma.fstt.atelier6.entities.Role;
import ma.fstt.atelier6.exceptions.BusinessException;
import ma.fstt.atelier6.exceptions.ResourceNotFoundException;
import ma.fstt.atelier6.repositories.PermissionRepository;
import ma.fstt.atelier6.repositories.RoleRepository;
import ma.fstt.atelier6.repositories.UserRepository;
import ma.fstt.atelier6.services.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<RoleDto> findAll() {
        return roleRepository.findAll(Sort.by("name")).stream().map(DtoMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoleDto findById(Long id) {
        return DtoMapper.toDto(get(id));
    }

    @Override
    public RoleDto create(RoleRequest request) {
        String name = normalize(request.name());
        if (roleRepository.existsByName(name)) {
            throw new BusinessException("Le role " + name + " existe deja");
        }
        Role role = Role.builder()
                .name(name)
                .description(request.description())
                .permissions(loadPermissions(request.permissionIds()))
                .build();
        return DtoMapper.toDto(roleRepository.save(role));
    }

    @Override
    public RoleDto update(Long id, RoleRequest request) {
        Role role = get(id);
        String name = normalize(request.name());
        roleRepository.findByName(name)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new BusinessException("Le role " + name + " existe deja");
                });
        role.setName(name);
        role.setDescription(request.description());
        if (request.permissionIds() != null) {
            role.setPermissions(loadPermissions(request.permissionIds()));
        }
        return DtoMapper.toDto(role);
    }

    @Override
    public RoleDto setPermissions(Long id, Set<Long> permissionIds) {
        Role role = get(id);
        role.setPermissions(loadPermissions(permissionIds));
        return DtoMapper.toDto(role);
    }

    @Override
    public void delete(Long id) {
        Role role = get(id);
        if (userRepository.existsByRoleId(id)) {
            throw new BusinessException("Impossible de supprimer le role " + role.getName()
                    + " : il est attribue a des utilisateurs");
        }
        roleRepository.delete(role);
    }

    private Role get(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role introuvable : " + id));
    }

    private Set<Permission> loadPermissions(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        List<Permission> found = permissionRepository.findAllById(ids);
        if (found.size() != ids.size()) {
            throw new ResourceNotFoundException("Une ou plusieurs permissions sont introuvables");
        }
        return new HashSet<>(found);
    }

    private static String normalize(String name) {
        String n = name.trim().toUpperCase().replace(' ', '_');
        return n.startsWith("ROLE_") ? n.substring(5) : n;
    }
}
