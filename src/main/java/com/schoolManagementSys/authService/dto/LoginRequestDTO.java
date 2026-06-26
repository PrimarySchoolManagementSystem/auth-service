package com.schoolManagementSys.authService.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class LoginRequestDTO {
//    private String username;
    private String password;
//    private String email;
    private String identifier; // username | email | studentNumber
//    REMEMBER: email, username studentNumber are not coming from one service.
//    studentNumber is coming from enrollmentService and its imported in student class in userService
}
