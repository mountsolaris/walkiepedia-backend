package com.walkspring.services;

import com.walkspring.dtos.AuthDTO;
import com.walkspring.dtos.LoginDTO;
import com.walkspring.dtos.RegisterDTO;
import com.walkspring.dtos.user.UserResponseDTO;
import com.walkspring.dtos.UserDTO;
import com.walkspring.entities.User;
import com.walkspring.enums.UserRole;
import com.walkspring.exceptions.EmptyOptionalException;
import com.walkspring.exceptions.UserAlreadyExistsException;
import com.walkspring.repositories.UserCrudRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.ConversionService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    TokenService tokenService;

    @Autowired
    UserCrudRepository userCrudRepository;

    @Autowired
    ConversionService1 conversionService;

    @Autowired
    PasswordEncoder passwordEncoder;

    public AuthDTO login(LoginDTO loginDTO){

        User user = getUserByUsernameOrEmail(loginDTO);
        String username = user.getUsername().toLowerCase();

        String temp = loginDTO.getPassword();

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, loginDTO.getPassword()));

        String jwt = tokenService.generateTokenWithClaims(user);

        return new AuthDTO(
                user.getUserId(),
                user.getUsername().toLowerCase(),
                user.getEmail(),
                user.getUserRole().getLabel(),
                jwt);

    }

    public AuthDTO register(RegisterDTO registerDTO) throws UserAlreadyExistsException{


        User user = new User(registerDTO.getUsername().toLowerCase(), registerDTO.getEmail(),/* Das Passwort muss verschlüsselt werden!!*/ passwordEncoder.encode(registerDTO.getPassword()), UserRole.USER);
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


    // Die zwei folgenden Methoden sind nur fancy um sich leichet zu tun beim auslesen aus der Datenbank und das Option zu überprüfen
    public User getUserByUsernameOrEmail(LoginDTO loginDTO){
        return getUserFromOptional(
                userCrudRepository.findByUsernameOrEmail(loginDTO.getUsername().toLowerCase(), null)
        );
    }


    public User getUserFromOptional(Optional<User> userOptional){
        User user;
        try {
            user = conversionService.getEntityFromOptional(userOptional);
        }catch (EmptyOptionalException e){
            throw new UsernameNotFoundException("Kein entsprechender User in der Datenbank gefunden!");
        }
        return user;
    }

    public List<UserDTO> getAllUsers(){
        List <User> userList = userCrudRepository.findAll();
        List<UserDTO> userDTOList = new ArrayList<>();
        for (User user : userList) {
            userDTOList.add(new UserDTO(user.getUserId(),user.getUsername(), user.getEmail()));
        }
        return userDTOList;
    }

    public UserDTO deleteUser(int userId){
        Optional<User> userOptional = userCrudRepository.findById(userId);
        User user = getUserFromOptional(userOptional);
        UserDTO userDTO = new UserDTO(user.getUserId(), user.getUsername(), user.getEmail());
        userCrudRepository.delete(user);
        return userDTO;
    }

    public UserDTO editUser(int userId, UserDTO userDTO){
        Optional<User> userOptional = userCrudRepository.findById(userId);
        User user = getUserFromOptional(userOptional);
        user.setUsername(userDTO.getUsername());
        user.setEmail(userDTO.getEmail());
        userCrudRepository.save(user);
        return new UserDTO(user.getUserId(), user.getUsername(), user.getEmail());
    }

    public UserResponseDTO userToDTO(User user) {
        return new UserResponseDTO(user.getUsername(), user.getUserImage() != null ? user.getUserImage().getImageId() : 0);
    }

}

