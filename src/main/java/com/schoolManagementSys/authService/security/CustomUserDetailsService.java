package com.schoolManagementSys.authService.security;

import com.schoolManagementSys.authService.model.UserAccount;
import com.schoolManagementSys.authService.repository.UserAccountRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
//@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    @Autowired
    private UserAccountRepository userAccountRepository;

    @Override
    public UserDetails loadUserByUsername(String principal)
            throws UsernameNotFoundException {

        Long personId;
        try {
            personId = Long.parseLong(principal);
        } catch (NumberFormatException e) {
            throw new UsernameNotFoundException("Invalid principal");
        }

        UserAccount user = userAccountRepository.findByPersonId(personId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return new org.springframework.security.core.userdetails.User(
                String.valueOf(user.getPersonId()),   // principal
                user.getPasswordHash(),
                user.isEnabled(),
                true,
                true,
                !user.isLocked(),
                user.getRoles().stream()
                        .map(role -> new SimpleGrantedAuthority(role.getName()))
                        .collect(Collectors.toSet())
        );
    }
}
