package com.walkspring.controller;

import com.walkspring.dtos.AuthDTO;
import com.walkspring.dtos.LoginDTO;
import com.walkspring.dtos.RegisterDTO;
import com.walkspring.exceptions.UserAlreadyExistsException;
import com.walkspring.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/auth")
public class AuthController {

    @Autowired
    private UserService userService;


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO loginDTO){

        AuthDTO authDTO;

        try {
            authDTO = userService.login(loginDTO);
        }catch (UsernameNotFoundException e){
            return  new ResponseEntity<>(e.getMessage(), HttpStatus.UNAUTHORIZED);
        }  catch (Exception e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.OK);
//            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);

        }
        return new ResponseEntity<>(authDTO, HttpStatus.OK);
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterDTO registerDTO){

        AuthDTO authDTO;

        try {
            authDTO = userService.register(registerDTO);
        }catch (UserAlreadyExistsException e){
            return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
        } catch (Exception e){
            System.out.println(e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(authDTO, HttpStatus.CREATED);
    }
}
