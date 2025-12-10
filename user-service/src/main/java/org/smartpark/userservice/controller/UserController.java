package org.smartpark.userservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.smartpark.userservice.domain.dto.UserCreateUpdateDto;
import org.smartpark.userservice.domain.dto.UserReadDto;
import org.smartpark.userservice.domain.entity.Role;
import org.smartpark.userservice.domain.entity.User;
import org.smartpark.userservice.mapper.UserMapper;
import org.smartpark.userservice.repository.RoleRepository;
import org.smartpark.userservice.service.IUserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final IUserService userService;
    private final UserMapper userMapper;
    private final RoleRepository roleRepository;

    @PostMapping
    public ResponseEntity<UserReadDto> createUser(@Valid @RequestBody UserCreateUpdateDto dto) {
        User user = userMapper.toEntity(dto);

        // Set roles if provided
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            Set<Role> roles = new HashSet<>();
            for (Long roleId : dto.getRoleIds()) {
                roleRepository.findById(roleId).ifPresent(roles::add);
            }
            user.setRoles(roles);
        }

        User createdUser = userService.createUser(user);
        UserReadDto readDto = userMapper.toReadDto(createdUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(readDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserReadDto> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        UserReadDto readDto = userMapper.toReadDto(user);
        return ResponseEntity.ok(readDto);
    }

    @GetMapping
    public ResponseEntity<List<UserReadDto>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        List<UserReadDto> readDtos = users.stream()
                .map(userMapper::toReadDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(readDtos);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserReadDto> updateUser(@PathVariable Long id, @Valid @RequestBody UserCreateUpdateDto dto) {
        User existingUser = userService.getUserById(id);
        userMapper.partialUpdate(dto, existingUser);

        // Update roles if provided
        if (dto.getRoleIds() != null) {
            Set<Role> roles = new HashSet<>();
            for (Long roleId : dto.getRoleIds()) {
                roleRepository.findById(roleId).ifPresent(roles::add);
            }
            existingUser.setRoles(roles);
        }

        User updatedUser = userService.updateUser(existingUser);
        UserReadDto readDto = userMapper.toReadDto(updatedUser);
        return ResponseEntity.ok(readDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{userId}/roles/{roleId}")
    public ResponseEntity<UserReadDto> addRoleToUser(@PathVariable Long userId, @PathVariable Long roleId) {
        User user = userService.addRole(userId, roleId);
        UserReadDto readDto = userMapper.toReadDto(user);
        return ResponseEntity.ok(readDto);
    }

    @DeleteMapping("/{userId}/roles/{roleId}")
    public ResponseEntity<UserReadDto> removeRoleFromUser(@PathVariable Long userId, @PathVariable Long roleId) {
        User user = userService.removeRole(userId, roleId);
        UserReadDto readDto = userMapper.toReadDto(user);
        return ResponseEntity.ok(readDto);
    }
}

