package com.walkspring.dtos;

import lombok.*;

import java.util.Set;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AuthDTO {
    private int userId;
    private String username;
    private String email;
    private String role;
    private String jwt;
}
