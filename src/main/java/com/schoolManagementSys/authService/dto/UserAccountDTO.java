package com.schoolManagementSys.authService.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
//@Setter
@Builder
public class UserAccountDTO {
    private Long id;
    private Long personId;
    private String username;
    private boolean enabled;
    private boolean locked;
    private Set<String> roles;
    private LocalDateTime createdAt;
}
