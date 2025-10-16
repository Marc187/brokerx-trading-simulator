package com.brokerx.adapters.in.web.forms;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterForm {
//  @Email @NotBlank private String email;
//
//  @NotBlank
//  @Size(min = 8, message = "Password must be at least 8 characters")
//  private String password;
//
//  @NotBlank private String firstName;
//
//  @NotBlank private String lastName;

    private String email;
    private String password;
    private String firstName;
    private String lastName;
}
