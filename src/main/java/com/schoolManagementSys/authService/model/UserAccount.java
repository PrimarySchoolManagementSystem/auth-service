package com.schoolManagementSys.authService.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "user_accounts")
public class UserAccount { // might need to remove noargs, allargs and builder annotations
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long personId; // Reference to UserService entity
//    consider adding enrollmentId referencing enrollmentService entity that has been referenced in userService entity(Student)

    @Column(nullable = false)
    private String passwordHash;

    private boolean enabled = true;
    private boolean locked = false;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_account_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )  /// Revise this not to use @JoinTable its not advisable in microservice
    private Set<Role> roles = new HashSet<>();

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }



//    @Id
//    @GeneratedValue
//    private Long id;
//
//    @Column(nullable = false, unique = true)
//    private Long personId; // from UserService // SAME personId as Student / Guardian
//
//    @Column(unique = true)
//    private String username;
//
//    @Column(nullable = false, unique = true)
//    private String email;
//
//    @Column(nullable = false)
//    private String passwordHash;
//
//    private boolean enabled = true;
//    private boolean locked = false;
//
//    private LocalDateTime createdAt;
//    private LocalDateTime updatedAt;
//
//    @ManyToMany(fetch = FetchType.EAGER)
//    @JoinTable(
//            name = "user_roles",
//            joinColumns = @JoinColumn(name = "user_account_id"),
//            inverseJoinColumns = @JoinColumn(name = "role_id")
//    )
//    private Set<Role> roles = new HashSet<>();
//
//    @PrePersist
//    public void onCreate() {
//        createdAt = LocalDateTime.now();
//    }
//
//    @PreUpdate
//    public void onUpdate() {
//        updatedAt = LocalDateTime.now();
//    }
}
