package com.schoolManagementSys.authService.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequestDTO {
    private Long personId; // REQUIRED from userService
    private String password;
    private String role; // e.g., ROLE_USER




//    private Long personId;
//    private String username;
//    private String password;
//    private String email;
//    private String role;
}
