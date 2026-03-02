package com.lam.auth.dto;

@Getter
@Setter
public class VerifyOtpRequest {

    @NotBlank
    private String phone;

    @NotBlank
    private String otp;
}