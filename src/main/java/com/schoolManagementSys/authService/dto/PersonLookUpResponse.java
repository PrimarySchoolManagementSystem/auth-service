package com.schoolManagementSys.authService.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PersonLookUpResponse {
    private Long personId;
    private String userType; // STUDENT | GUARDIAN | TEACHER
}
