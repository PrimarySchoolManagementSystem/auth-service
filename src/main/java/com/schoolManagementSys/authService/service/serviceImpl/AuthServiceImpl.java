package com.schoolManagementSys.authService.service.serviceImpl;

import com.schoolManagementSys.authService.dto.PasswordResetNotificationRequest;
import com.schoolManagementSys.authService.dto.PersonLookUpResponse;
import com.schoolManagementSys.authService.dto.UpdateProfileDTO;
import com.schoolManagementSys.authService.model.PasswordResetToken;
import com.schoolManagementSys.authService.model.Role;
import com.schoolManagementSys.authService.model.UserAccount;
import com.schoolManagementSys.authService.repository.PasswordResetTokenRepository;
import com.schoolManagementSys.authService.repository.RoleRepository;
import com.schoolManagementSys.authService.service.AuthService;
import com.schoolManagementSys.authService.repository.UserAccountRepository;
import com.schoolManagementSys.authService.service.EmailService;
import com.schoolManagementSys.authService.service.UserServiceClient;
import com.schoolManagementSys.authService.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {
    @Autowired
    private UserAccountRepository userAccountRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserServiceClient userServiceClient;

    @Autowired
    private EmailService emailService;


    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    /**
     * REGISTER
     * - personId must already exist in user-service
     * - auth-service only stores credentials + roles
     */
    @Override
    public UserAccount register(Long personId, String password, String roleName) {

        // Prevent duplicate auth accounts
        if (userAccountRepository.existsByPersonId(personId)) {
            throw new IllegalStateException("Auth account already exists for this person");
        }

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException("Invalid role: " + roleName));

        UserAccount user = new UserAccount();
        user.setPersonId(personId);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.getRoles().add(role);

        return userAccountRepository.save(user);
    }

    /**
     * LOGIN
     * identifier = username | email | studentNumber
     * Step 1: Resolve identifier → personId via user-service
     * Step 2: Authenticate locally using personId
     */
    @Override
    public UserAccount authenticate(String identifier, String password) {

        // 🔹 Call user-service to resolve identifier → personId
        PersonLookUpResponse person = userServiceClient.findByIdentifier(identifier);

        if (person == null || person.getPersonId() == null) {
            throw new UsernameNotFoundException("Invalid login credentials");
        }

        UserAccount user = userAccountRepository.findByPersonId(person.getPersonId())
                .orElseThrow(() -> new UsernameNotFoundException("Auth account not found"));

        if (!user.isEnabled() || user.isLocked()) {
            throw new IllegalStateException("Account is disabled or locked");
        }

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid login credentials");
        }

        return user;
    }


    @Override
    @Transactional
    public void updateProfile(String identifier, UpdateProfileDTO dto) {

        UserAccount user = findByIdentifier(identifier);

        if (dto.getNewPassword() == null || dto.getCurrentPassword() == null) {
            throw new IllegalArgumentException("Current and new password are required");
        }

        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid current password");
        }

        user.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));
        userAccountRepository.save(user);
    }


    @Override
    @Transactional
    public void requestPasswordReset(String identifier) {

        // 1️⃣ Resolve person
        PersonLookUpResponse person =
                userServiceClient.findByIdentifier(identifier);

        // 2️⃣ Find auth account
        UserAccount user = userAccountRepository.findByPersonId(person.getPersonId())
                .orElseThrow(() -> new RuntimeException("Auth account not found"));

        // 3️⃣ Generate token
        String token = UUID.randomUUID().toString();

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpiryDate(LocalDateTime.now().plusMinutes(30));

        passwordResetTokenRepository.save(resetToken);

        // 4️⃣ Notify UserService ONLY
        userServiceClient.sendPasswordResetToken(
                new PasswordResetNotificationRequest(
                        person.getPersonId(),
                        token
                )
        );
    }

    @Override
    public UserAccount findByIdentifier(String identifier) {

        // 1️⃣ Ask UserService to resolve identifier
        PersonLookUpResponse person =
                userServiceClient.findByIdentifier(identifier);

        // 2️⃣ Find auth account using ONLY personId
        return userAccountRepository.findByPersonId(person.getPersonId())
                .orElseThrow(() -> new RuntimeException("Auth account not found"));
    }



//    @Override
//    public UserAccount register(String username, String email, String password, String roleName) {
//
//        if (email != null && userAccountRepository.existsByEmail(email)) {
//            throw new RuntimeException("Email already in use");
//        }
//
//        Role role = roleRepository.findByName(roleName)
//                .orElseThrow(() -> new RuntimeException("Role not found"));
//
//        UserAccount user = UserAccount.builder()
//                .username(username)
//                .email(email)
//                .passwordHash(passwordEncoder.encode(password))
//                .enabled(true)
//                .locked(false)
//                .build();
//
//        user.getRoles().add(role);
//        return userAccountRepository.save(user);
//    }
//
//    @Override
//    public UserAccount findByUsername(String username) {
//        return userAccountRepository.findByUsername(username)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//    }
//
//    @Override
//    public UserAccount findByIdentifier(String identifier) {
//
//        Optional<UserAccount> user =
//                userAccountRepository.findByUsername(identifier);
//
//        if (user.isEmpty()) {
//            user = userAccountRepository.findByEmail(identifier);
//        }
//
//        if (user.isEmpty()) {
//            PersonLookUpResponse response =
//                    userServiceClient.findByStudentNumber(identifier);
//
//            user = userAccountRepository.findByPersonId(response.getPersonId());
//        }
//
//        return user.orElseThrow(() -> new RuntimeException("User not found"));
//    }
//
//    @Override
//    public String login(String identifier, String password) {
//
//        authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(identifier, password)
//        );
//
//        UserAccount user = findByIdentifier(identifier);
//        return jwtUtil.generateToken(user);
//    }

//    @Override
//    public void updateProfile(String identifier, UpdateProfileDTO dto) {
//
//        UserAccount user = findByIdentifier(identifier);
//
//        if (dto.getEmail() != null) {
//            user.setEmail(dto.getEmail());
//        }
//
//        if (dto.getNewPassword() != null) {
//            if (!passwordEncoder.matches(
//                    dto.getCurrentPassword(),
//                    user.getPasswordHash()
//            )) {
//                throw new RuntimeException("Invalid current password");
//            }
//            user.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));
//        }
//    }


//    @Override
//    public void requestPasswordReset(String email) {
//
//        UserAccount user = userAccountRepository.findByEmail(email)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        String token = UUID.randomUUID().toString();
//
//        PasswordResetToken resetToken = new PasswordResetToken();
//        resetToken.setToken(token);
//        resetToken.setUser(user);
//        resetToken.setExpiryDate(LocalDateTime.now().plusMinutes(30));
//
//        passwordResetTokenRepository.save(resetToken);
//
//        emailService.sendPasswordResetEmail(
//                user.getEmail(),
//                token
//        );

//        emailService.sendPasswordResetEmail(
//                user.getEmail(),
//                "Password Reset",
//                "Click link: https://app/reset?token=" + token
//        );
//    }


    public void resetPassword(String token, String newPassword) {

        PasswordResetToken resetToken =
                passwordResetTokenRepository.findByToken(token)
                        .orElseThrow(() -> new RuntimeException("Invalid token"));

        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Token expired");
        }

        UserAccount user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));

        userAccountRepository.save(user);   // ✅ persist password change
        passwordResetTokenRepository.delete(resetToken); // ✅ invalidate token
    }



}
