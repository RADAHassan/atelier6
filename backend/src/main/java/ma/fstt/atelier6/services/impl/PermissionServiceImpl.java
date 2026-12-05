package ma.fstt.atelier6.services.impl;

import ma.fstt.atelier6.dto.DtoMapper;
import ma.fstt.atelier6.dto.PermissionDto;
import ma.fstt.atelier6.dto.PermissionRequest;
import ma.fstt.atelier6.entities.Permission;
import ma.fstt.atelier6.exceptions.BusinessException;
import ma.fstt.atelier6.exceptions.ResourceNotFoundException;
import ma.fstt.atelier6.repositories.PermissionRepository;
import ma.fstt.atelier6.repositories.RoleRepository;
import ma.fstt.atelier6.services.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PermissionServiceImpl implements PermissionService {

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PermissionDto> findAll() {
        return permissionRepository.findAll(Sort.by("name")).stream().map(DtoMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PermissionDto findById(Long id) {
        return DtoMapper.toDto(get(id));
    }

    @Override
    public PermissionDto create(PermissionRequest request) {
        String name = normalize(request.name());
        if (permissionRepository.existsByName(name)) {
            throw new BusinessException("La permission " + name + " existe deja");
        }
        Permission p = Permission.builder().name(name).description(request.description()).build();
        return DtoMapper.toDto(permissionRepository.save(p));
    }

    @Override
    public PermissionDto update(Long id, PermissionRequest request) {
        Permission p = get(id);
        String name = normalize(request.name());
        permissionRepository.findByName(name)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new BusinessException("La permission " + name + " existe deja");
                });
        p.setName(name);
        p.setDescription(request.description());
        return DtoMapper.toDto(p);
    }

    @Override
    public void delete(Long id) {
        Permission p = get(id);
        // retirer la permission des roles qui la possedent avant suppression
        roleRepository.findAll().forEach(r -> r.getPermissions().remove(p));
        permissionRepository.delete(p);
    }

    private Permission get(Long id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission introuvable : " + id));
    }

    private static String normalize(String name) {
        return name.trim().toUpperCase().replace(' ', '_');
    }
}
