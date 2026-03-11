package com.solarev.auth.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users", uniqueConstraints = {
    @UniqueConstraint(columnNames = "email")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Size(max = 50)
  @Email
  private String email;

  @Size(max = 120)
  private String password;

  @Column(unique = true, length = 15)
  private String mobileNumber;

  @NotBlank
  private String userName;

  @Enumerated(EnumType.STRING)
  @Column(length = 20)
  private Role role;
}
