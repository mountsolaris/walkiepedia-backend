package com.walkspring.dtos;

import lombok.*;

import java.util.Set;

@Builder
@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AuthDTO {
    private final int userId;
    private final String username;
    private final String email;
    private final String role;
    private String jwt;
}
