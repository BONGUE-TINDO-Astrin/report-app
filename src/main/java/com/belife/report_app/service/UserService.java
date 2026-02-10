package com.belife.report_app.service;

import com.belife.report_app.Exeption.UserNotFoundException;
import com.belife.report_app.dto.UserDto;

import java.util.List;

public interface UserService {

//    @PreAuthorize("hasRole('ROLE_ADMIN')")
    UserDto createUser(UserDto user) throws Exception;

//    @PreAuthorize("hasRole('ROLE_ADMIN')")
    UserDto updateUser(Long id, UserDto user) throws Exception;

//    @PreAuthorize("hasRole('ROLE_ADMIN')")
    void deleteUser(Long id) throws UserNotFoundException;

//    @PreAuthorize("hasRole('ROLE_ADMIN')")
    List<UserDto> getAllUsers();
}