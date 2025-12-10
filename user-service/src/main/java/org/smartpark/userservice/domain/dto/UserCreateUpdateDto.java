package org.smartpark.userservice.domain.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserCreateUpdateDto {

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 20, message = "Password must be between 6 and 20 characters")
    private String password;

    @NotBlank(message = "Nom is required")
    @Size(max = 50, message = "Nom must not exceed 50 characters")
    private String nom;

    @NotBlank(message = "Prenom is required")
    @Size(max = 50, message = "Prenom must not exceed 50 characters")
    private String prenom;

    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Phone number should be valid", flags = Pattern.Flag.CASE_INSENSITIVE)
    private String telephone;

    @Builder.Default
    private Set<Long> roleIds = new HashSet<>();
}

