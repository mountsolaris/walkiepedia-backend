package com.walkspring.dtos;

import com.walkspring.enums.UserRole;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RegisterDTO {
    private String username;
    private String email;
    private String password;
    private UserRole role;
}
