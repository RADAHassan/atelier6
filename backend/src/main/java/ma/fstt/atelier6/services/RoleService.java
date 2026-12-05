package ma.fstt.atelier6.services;

import ma.fstt.atelier6.dto.RoleDto;
import ma.fstt.atelier6.dto.RoleRequest;

import java.util.List;
import java.util.Set;

public interface RoleService {
    List<RoleDto> findAll();
    RoleDto findById(Long id);
    RoleDto create(RoleRequest request);
    RoleDto update(Long id, RoleRequest request);
    RoleDto setPermissions(Long id, Set<Long> permissionIds);
    void delete(Long id);
}
