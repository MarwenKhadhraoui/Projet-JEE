package com.hotel.management.dto.response;

import com.hotel.management.enums.Role;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UtilisateurResponse {

    private Long id;

    private String nom;

    private String prenom;

    private String email;

    private Role role;

    private Boolean actif;

    private LocalDateTime dateCreation;
}