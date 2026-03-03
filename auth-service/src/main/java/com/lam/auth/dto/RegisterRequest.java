package com.lam.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {

    @Pattern(regexp = "^(0[0-9]{9})$", message = "Invalid phone")
    private String phone;

    @NotBlank
    private String password;
}