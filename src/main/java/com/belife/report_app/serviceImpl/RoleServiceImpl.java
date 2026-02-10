package com.belife.report_app.serviceImpl;

import com.belife.report_app.dto.RoleDto;
import com.belife.report_app.entity.Role;
import com.belife.report_app.repository.RoleRepository;
import com.belife.report_app.service.RoleService;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final ModelMapper modelMapper;

    public RoleServiceImpl(RoleRepository roleRepository, ModelMapper modelMapper) {
        this.roleRepository = roleRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public List<RoleDto> getAllRoles() {
        return roleRepository.findAll().stream()
                .map(role -> modelMapper.map(role, RoleDto.class))
                .collect(Collectors.toList());
    }

    @Override
    public RoleDto saveRole(RoleDto roleDto) {
        Role role = modelMapper.map(roleDto, Role.class);
        // On force les majuscules pour le nom technique, convention ERP
        role.setName(role.getName().toUpperCase());
        Role saved = roleRepository.save(role);
        return modelMapper.map(saved, RoleDto.class);
    }

    @Override
    public RoleDto updateRole(Long id, RoleDto roleDto) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role non trouvé"));
        role.setName(roleDto.getName());
        role.setDescription(roleDto.getDescription());
        roleRepository.saveAndFlush(role);
        return modelMapper.map(role, RoleDto.class);
    }

    @Override
    public void deleteRole(Long id) {
        // Idéalement, vérifier si le rôle est utilisé par un user avant de supprimer
        roleRepository.deleteById(id);
    }
}
