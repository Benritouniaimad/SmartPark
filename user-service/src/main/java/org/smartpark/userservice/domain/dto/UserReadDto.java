package org.smartpark.userservice.domain.dto;

import lombok.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserReadDto {
    private Long id;
    private String email;
    private String nom;
    private String prenom;
    private String telephone;
    private Instant createdAt;
    private Instant updatedAt;

    @Builder.Default
    private Set<RoleDto> roles = new HashSet<>();
}

