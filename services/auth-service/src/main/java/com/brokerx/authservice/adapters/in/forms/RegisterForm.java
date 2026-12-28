package com.brokerx.authservice.adapters.in.forms;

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
