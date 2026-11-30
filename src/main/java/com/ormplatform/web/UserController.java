package com.ormplatform.web;

import com.ormplatform.entity.User;
import com.ormplatform.service.UserService;
import com.ormplatform.web.dto.UserDto;
import java.util.ArrayList;
import java.util.List;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")

public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<Iterable<UserDto>> getAll() {
        List<UserDto> dtos = new ArrayList<>();
        userService.getAll().forEach(user -> dtos.add(toDto(user)));
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toDto(userService.getById(id)));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UserDto> getByEmail(@PathVariable String email) {
        return ResponseEntity.ok(toDto(userService.getByEmail(email)));
    }

    @GetMapping("/role/{role}")
    public ResponseEntity<Iterable<UserDto>> getByRole(@PathVariable User.Role role) {
        List<UserDto> dtos = new ArrayList<>();
        userService.getByRole(role).forEach(user -> dtos.add(toDto(user)));
        return ResponseEntity.ok(dtos);
    }

    @PostMapping
    public ResponseEntity<UserDto> create(@RequestBody @Valid UserCreateRequest request) {
        User user = userService.createUser(request.getName(), request.getEmail(), request.getRole());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(user));
    }

    private UserDto toDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setRole(UserDto.Role.valueOf(user.getRole().name()));
        dto.setPhone(user.getPhone());
        return dto;
    }

    public static class UserCreateRequest {
        @NotBlank(message = "Имя пользователя не должно быть пустым")
        @Size(max = 100, message = "Имя пользователя должно быть не более 100 символов")
        private String name;

        @NotBlank(message = "Email не должен быть пустым")
        @Email(message = "Некорректный формат email")
        @Size(max = 255, message = "Email должен быть не более 255 символов")
        private String email;

        @NotNull(message = "Роль пользователя обязательна")
        private User.Role role;
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public User.Role getRole() { return role; }
        public void setRole(User.Role role) { this.role = role; }
    }
}
