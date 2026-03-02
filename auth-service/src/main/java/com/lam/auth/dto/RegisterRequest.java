package com.lam.auth.dto;

@Getter
@Setter
public class RegisterRequest {

    @Pattern(regexp = "^(0[0-9]{9})$", message = "Invalid phone")
    private String phone;

    @NotBlank
    private String password;
}