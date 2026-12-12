package com.vendra.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name="username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name= "image_url", length = 255)
    private String imageUrl;

    @Column(name="city", length = 100)
    private String city;

    @Column(name="country", length = 100)
    private String country;

    @Column(name="phone_number", length = 20)
    private String phoneNumber;

    @Builder.Default // i put this here beacuse sometimes Lombok sets enabled to false when user is created
    @Column(name="enabled", nullable = false)
    private boolean enabled=true;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @CreationTimestamp
    @Column(name="user_created_at", nullable = false, updatable = false)
    private LocalDateTime userCreatedAt;

    @UpdateTimestamp
    @Column(name="user_updated_at", nullable = false)
    private LocalDateTime userUpdatedAt;

    @Column(name="last_login_at")
    private LocalDateTime lastLoginAt;
}
