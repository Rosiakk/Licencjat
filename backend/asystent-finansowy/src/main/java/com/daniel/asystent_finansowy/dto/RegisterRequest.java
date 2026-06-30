package com.daniel.asystent_finansowy.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Nazwa uzytkownika nie moze byc pusta") @Size(min=5, max = 30) String username,
        @NotBlank (message = "Email nie moze byc pusty") @Email String email,
        @NotBlank(message = "Haslo nie moze byc puste") @Size(min=5) String password
        ) {
}
