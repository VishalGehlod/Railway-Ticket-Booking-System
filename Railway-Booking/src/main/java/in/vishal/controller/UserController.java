package in.vishal.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import in.vishal.security.JwtService;
import in.vishal.dto.LoginResponseDTO;
import in.vishal.dto.UserResponseDTO;
import in.vishal.entity.User;
import in.vishal.service.UserService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

	private final UserService userService;
	private final JwtService jwtService;

	public UserController(
	        UserService userService,
	        JwtService jwtService) {
	    this.userService = userService;
	    this.jwtService = jwtService;
	}


@PostMapping("/register")
public ResponseEntity<UserResponseDTO> registerUser(
        @Valid @RequestBody User user) {

    User savedUser = userService.registerUser(user);

    UserResponseDTO response = new UserResponseDTO(
            savedUser.getId(),
            savedUser.getName(),
            savedUser.getEmail(),
            savedUser.getPhone()
    );

    return ResponseEntity.ok(response);
}


    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {

        User user = userService.getUserById(id);

        return ResponseEntity.ok(user);
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {

        List<User> users = userService.getAllUsers();

        return ResponseEntity.ok(users);
    }
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> loginUser(
            @RequestParam String email,
            @RequestParam String password) {

        User user = userService.loginUser(email, password);

        String token = jwtService.generateToken(
                user.getEmail(),
                user.getRole()
                );
        LoginResponseDTO response = new LoginResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                token
        );

        return ResponseEntity.ok(response);
    }
}