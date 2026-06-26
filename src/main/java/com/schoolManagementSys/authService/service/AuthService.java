package com.schoolManagementSys.authService.service;

import com.schoolManagementSys.authService.dto.UpdateProfileDTO;
import com.schoolManagementSys.authService.model.UserAccount;

public interface AuthService {
//    UserAccount findByUsername(String username);

//    UserAccount register(String username, String email, String password, String role);

//    String login(String identifier, String password);

    UserAccount findByIdentifier(String identifier);

     void updateProfile(String identifier, UpdateProfileDTO dto);

    void requestPasswordReset(String email);

    void resetPassword(String token, String newPassword);

    UserAccount authenticate(String identifier, String password);

    UserAccount register(Long personId, String password, String role);
}
