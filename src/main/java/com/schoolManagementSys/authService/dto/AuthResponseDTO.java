package com.schoolManagementSys.authService.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.Set;

@Getter
@Builder
public class AuthResponseDTO {
    private Long userId;
    private Long personId; // always from authService UserAccount
    private Set<String> roles;
    private String token;



//    private Long userId;
//    private Long personId;
//    private String username;
//    private String email;
//    private Set<String> roles;
//    private String token;
}
