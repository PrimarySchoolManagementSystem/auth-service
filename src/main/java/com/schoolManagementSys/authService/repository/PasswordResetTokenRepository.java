package com.schoolManagementSys.authService.repository;

import com.schoolManagementSys.authService.model.PasswordResetToken;
import com.schoolManagementSys.authService.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
//    Optional<PasswordResetTokenRepository> findByToken(String token);

    Optional<PasswordResetToken> findByToken(String token);

    Optional<PasswordResetToken> findByUser(UserAccount user);

    void deleteByUser(UserAccount user);

}
