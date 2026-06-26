package com.schoolManagementSys.authService.controller;

import com.schoolManagementSys.authService.dto.AuthResponseDTO;
import com.schoolManagementSys.authService.dto.RegisterRequestDTO;
import com.schoolManagementSys.authService.dto.LoginRequestDTO;
import com.schoolManagementSys.authService.dto.UpdateProfileDTO;
import com.schoolManagementSys.authService.model.UserAccount;
import com.schoolManagementSys.authService.model.Role;
import com.schoolManagementSys.authService.service.AuthService;
import com.schoolManagementSys.authService.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthService authService;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@RequestBody RegisterRequestDTO request) {
        // Only personId + password + role
        UserAccount user = authService.register(request.getPersonId(), request.getPassword(), request.getRole());

        String token = jwtUtil.generateToken(user);

        AuthResponseDTO response = AuthResponseDTO.builder()
                .userId(user.getId())
                .personId(user.getPersonId())
                .roles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))
                .token(token)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody LoginRequestDTO request) {
        UserAccount user = authService.authenticate(request.getIdentifier(), request.getPassword());
        String token = jwtUtil.generateToken(user);

        AuthResponseDTO response = AuthResponseDTO.builder()
                .userId(user.getId())
                .personId(user.getPersonId())
                .roles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()))
                .token(token)
                .build();

        return ResponseEntity.ok(response);
    }




//    @PostMapping("/register")
//    public ResponseEntity<AuthResponseDTO> register(
//            @RequestBody RegisterRequestDTO request
//    ) {
//        UserAccount user = authService.register(
//                request.getUsername(),   // may be null
//                request.getEmail(),      // REQUIRED
//                request.getPassword(),
//                "ROLE_USER"
//        );
//
//        String token = jwtUtil.generateToken(user);
//
//        AuthResponseDTO response = AuthResponseDTO.builder()
//                .userId(user.getId())
//                .personId(user.getPersonId())
//                .username(user.getUsername()) // nullable is OK
//                .email(user.getEmail())       // ✅ REQUIRED
//                .roles(
//                        user.getRoles().stream()
//                                .map(Role::getName)
//                                .collect(Collectors.toSet())
//                )
//                .token(token)
//                .build();
//
//        return ResponseEntity.status(HttpStatus.CREATED).body(response);
//    }
//
//    @PostMapping("/login")
//    public ResponseEntity<AuthResponseDTO> login(
//            @RequestBody LoginRequestDTO request
//    ) {
//        String token = authService.login(
//                request.getIdentifier(),   // email | username | studentNumber
//                request.getPassword()
//        );
//
//        UserAccount user =
//                authService.findByIdentifier(request.getIdentifier());
//
//        AuthResponseDTO response = AuthResponseDTO.builder()
//                .userId(user.getId())
//                .personId(user.getPersonId())
//                .username(user.getUsername())
//                .email(user.getEmail())
//                .roles(
//                        user.getRoles().stream()
//                                .map(Role::getName)
//                                .collect(Collectors.toSet())
//                )
//                .token(token)
//                .build();
//
//        return ResponseEntity.ok(response);
//    }


    @PutMapping("/profile")
    public ResponseEntity<Void> updateProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UpdateProfileDTO dto
    ) {
        authService.updateProfile(userDetails.getUsername(), dto);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/password-reset/request")
    public ResponseEntity<Void> requestPasswordReset(
            @RequestParam String email
    ) {
        authService.requestPasswordReset(email);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/password-reset/confirm")
    public ResponseEntity<Void> resetPassword(
            @RequestParam String token,
            @RequestParam String newPassword
    ) {
        authService.resetPassword(token, newPassword);
        return ResponseEntity.noContent().build();
    }

}
