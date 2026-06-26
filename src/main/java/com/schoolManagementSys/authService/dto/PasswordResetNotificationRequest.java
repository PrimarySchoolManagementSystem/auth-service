package com.schoolManagementSys.authService.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class PasswordResetNotificationRequest {
    private Long personId;
    private String token;
}
