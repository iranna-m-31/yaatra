package com.yaatraa.model;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
  private String id;
  private String email;
  private String passwordHash;
  private String role;
  private String displayName;
  private boolean emailVerified;
  private Instant createdAt;
}
