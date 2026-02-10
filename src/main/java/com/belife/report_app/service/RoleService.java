package com.belife.report_app.service;

import com.belife.report_app.dto.RoleDto;

import java.util.List;

public interface RoleService {

    List<RoleDto> getAllRoles();
    RoleDto saveRole(RoleDto roleDto);
    RoleDto updateRole(Long id, RoleDto roleDto);
    void deleteRole(Long id);
}
