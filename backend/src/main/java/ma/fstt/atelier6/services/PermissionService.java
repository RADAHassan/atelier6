package ma.fstt.atelier6.services;

import ma.fstt.atelier6.dto.PermissionDto;
import ma.fstt.atelier6.dto.PermissionRequest;

import java.util.List;

public interface PermissionService {
    List<PermissionDto> findAll();
    PermissionDto findById(Long id);
    PermissionDto create(PermissionRequest request);
    PermissionDto update(Long id, PermissionRequest request);
    void delete(Long id);
}
