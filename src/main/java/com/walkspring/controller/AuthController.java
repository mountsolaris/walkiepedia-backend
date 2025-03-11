package com.walkspring.controller;

import com.walkspring.dtos.AuthDTO;
import com.walkspring.dtos.LoginDTO;
import com.walkspring.dtos.RegisterDTO;
import com.walkspring.dtos.UserDTO;
import com.walkspring.entities.User;
import com.walkspring.exceptions.UserAlreadyExistsException;
import com.walkspring.services.AuthenticatedUserService;
import com.walkspring.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/auth")
public class AuthController {

    @Autowired
    private UserService userService;
    @Autowired
    private AuthenticatedUserService authenticatedUserService;


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO loginDTO) {

        AuthDTO authDTO;

        try {
            authDTO = userService.login(loginDTO);
        } catch (UsernameNotFoundException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.UNAUTHORIZED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.OK);
//            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);

        }
        return new ResponseEntity<>(authDTO, HttpStatus.OK);
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterDTO registerDTO) {
        return handleUserRegistration(registerDTO);
    }

    @PostMapping("/create")
    public ResponseEntity<?> createNewUser(@RequestBody RegisterDTO registerDTO) {
        return handleUserRegistration(registerDTO);
    }

    @GetMapping("/allUsers")
    public ResponseEntity<?> getAllUsers() {
        return new ResponseEntity<>(userService.getAllUsers(), HttpStatus.OK);
    }

    @DeleteMapping("/deleteUser/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable int userId) {
        try {
            UserDTO userDTO = userService.deleteUser(userId);
            return ResponseEntity.ok(userDTO);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/editUser/{userId}")
    public ResponseEntity<UserDTO> editUser(@PathVariable int userId, @RequestBody UserDTO userDTO) {
        UserDTO updatedUser = userService.editUser(userId, userDTO);
        return new ResponseEntity<>(updatedUser, HttpStatus.OK);
    }

    @GetMapping("/me")
    public ResponseEntity<AuthDTO> getCurrentUser(Authentication authentication) {
        User user = authenticatedUserService.getAuthenticatedUser(authentication);
        AuthDTO authDTO = new AuthDTO(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getUserRole().toString()
        );
        return new ResponseEntity<>(authDTO, HttpStatus.OK);
    }


    private ResponseEntity<?> handleUserRegistration(RegisterDTO registerDTO) {
        try {
            AuthDTO authDTO = userService.register(registerDTO);
            return new ResponseEntity<>(authDTO, HttpStatus.CREATED);
        } catch (UserAlreadyExistsException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
        } catch (Exception e) {
            System.out.println(e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}
