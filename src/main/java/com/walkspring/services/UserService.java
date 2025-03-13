package com.walkspring.services;

import com.walkspring.dtos.auth.AuthDTO;
import com.walkspring.dtos.auth.LoginDTO;
import com.walkspring.dtos.user.UserRegisterDTO;
import com.walkspring.dtos.user.UserResponseDTO;
import com.walkspring.dtos.user.UserEditDTO;
import com.walkspring.entities.User;
import com.walkspring.enums.UserRole;
import com.walkspring.exceptions.UserAlreadyExistsException;
import com.walkspring.exceptions.UserNotFoundException;
import com.walkspring.repositories.UserCrudRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    TokenService tokenService;

    @Autowired
    UserCrudRepository userCrudRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    public AuthDTO login(LoginDTO loginDTO) {

        User user = getUserByUsernameOrEmail(loginDTO);
        String username = user.getUsername();

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken
                (username, loginDTO.getPassword()));

        String jwt = tokenService.generateTokenWithClaims(user);

        return new AuthDTO(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getUserRole().getLabel(),
                jwt);
    }

    public AuthDTO register(UserRegisterDTO registerDTO) throws UserAlreadyExistsException {
        boolean exists = userCrudRepository.existsByUsernameIgnoreCase(registerDTO.getUsername());
        if (exists) {
            throw new UserAlreadyExistsException("User " + registerDTO.getUsername() + " already exists.");
        }

        UserRole userRole = (registerDTO.getRole() != null) ? registerDTO.getRole() : UserRole.USER;

        User user = new User(
                registerDTO.getUsername(),
                registerDTO.getEmail(),
                passwordEncoder.encode(registerDTO.getPassword()),
                userRole
        );
        userCrudRepository.save(user);

        String jwt = tokenService.generateTokenWithClaims(user);


        return new AuthDTO(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getUserRole().getLabel(),
                jwt
        );
    }

    public User getUserByUsernameOrEmail(LoginDTO loginDTO) {
        return userCrudRepository.findByUsernameOrEmail(loginDTO.getUsername().toLowerCase(), null)
                .orElseThrow(() -> new UserNotFoundException(loginDTO.getUsername()));
    }

    public List<UserEditDTO> getAllUsers() {
        List<User> userList = userCrudRepository.findAll();
        List<UserEditDTO> dtoList = new ArrayList<>();
        for (User user : userList) {
            dtoList.add(new UserEditDTO(user.getUserId(), user.getUsername(), user.getEmail()));
        }
        return dtoList;
    }

    public UserEditDTO deleteUser(int userId) {
        User user = userCrudRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User ID " + userId + " not found."));
        UserEditDTO userEditDTO = new UserEditDTO(user.getUserId(), user.getUsername(), user.getEmail());
        userCrudRepository.delete(user);
        return userEditDTO;
    }

    public UserEditDTO editUser(int userId, UserEditDTO dto) {
        User user = userCrudRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User ID " + userId + " not found."));
        UserRole userRole = (dto.getRole() != null) ? dto.getRole() : UserRole.USER;
        String password = (dto.getPassword() != null)
                ? passwordEncoder.encode(dto.getPassword())
                : user.getPassword();

        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(password);
        user.setUserRole(userRole);

        userCrudRepository.save(user);
        return new UserEditDTO(user.getUserId(), user.getUsername(), user.getEmail(), null, user.getUserRole());
    }

    public UserResponseDTO userToDTO(User user) {
        return new UserResponseDTO(user.getUsername(), user.getUserImage() != null ? user.getUserImage().getImageId() : 0);
    }

}

