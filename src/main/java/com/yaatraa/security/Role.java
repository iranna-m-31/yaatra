package com.yaatraa.security;

public enum Role {
  TRAVELLER,
  PROVIDER,
  ADMIN;

  public String authority() {
    return "ROLE_" + name();
  }

  public static Role fromString(String value) {
    if (value == null || value.isBlank()) {
      return TRAVELLER;
    }
    return Role.valueOf(value.trim().toUpperCase());
  }
}
