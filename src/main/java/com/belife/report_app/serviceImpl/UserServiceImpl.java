package com.belife.report_app.serviceImpl;

import com.belife.report_app.Exeption.RoleNotFoundException;
import com.belife.report_app.Exeption.UserNotFoundException;
import com.belife.report_app.dto.RoleDto;
import com.belife.report_app.dto.UserDto;
import com.belife.report_app.entity.Role;
import com.belife.report_app.entity.User;
import com.belife.report_app.repository.RoleRepository;
import com.belife.report_app.repository.UserRepository;
import com.belife.report_app.service.UserService;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional // Gère les transactions (commit/rollback) automatiquement
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository, ModelMapper modelMapper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.modelMapper = modelMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public UserDto createUser(UserDto userDto) throws Exception {
        User user = modelMapper.map(userDto, User.class);

        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        // Gestion des rôles pour la création
        updateRolesFromDto(user, userDto.getRoles());

        // Sauvegarde
        User savedUser = userRepository.save(user);
        return convertToDto(savedUser);
    }

    @Override
    public UserDto updateUser(Long id, UserDto userDto) throws Exception {
        // 1. On cherche l'utilisateur existant
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Utilisateur non trouvé"));

        // 2. Mise à jour des champs simples
        existingUser.setUsername(userDto.getUsername());
        existingUser.setEmail(userDto.getEmail());

        // 3. Mise à jour du mot de passe seulement si fourni
        if (userDto.getPassword() != null && !userDto.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(userDto.getPassword()));
        }
        // On vide les anciens rôles et on remet les nouveaux
        updateRolesFromDto(existingUser, userDto.getRoles());

        User updatedUser = userRepository.save(existingUser);
        return convertToDto(updatedUser);
    }

    @Override
    public void deleteUser(Long id) throws UserNotFoundException {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException("Impossible de supprimer : Utilisateur introuvable.");
        }
        userRepository.deleteById(id);
    }

    private UserDto convertToDto(User user) {
        return modelMapper.map(user, UserDto.class);
    }

    /**
     * Cette méthode fait le pont inverse : DTO vers Entité (Base de données).
     * Elle va chercher les vrais objets Role en base pour les associer au User.
     */
    private void updateRolesFromDto(User user, Set<RoleDto> roleDtos) throws RoleNotFoundException {
        if (roleDtos == null) return;
        Set<Role> rolesEntities = new HashSet<>();
        for (RoleDto dto : roleDtos) {
            // On cherche par ID (plus sûr) ou par Nom
            Role role = roleRepository.findById(dto.getId())
                    .orElseThrow(() -> new RoleNotFoundException("Rôle introuvable : " + dto.getName()));
            rolesEntities.add(role);
        }
        user.setRoles(rolesEntities);
    }

}