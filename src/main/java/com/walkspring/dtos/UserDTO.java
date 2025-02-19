package com.walkspring.dtos;

import lombok.*;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data

public class UserDTO {
    private int userId;
    private String username;
    private String email;

}
