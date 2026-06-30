package com.daniel.asystent_finansowy.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Nazwa uzytkownika nie moze byc pusta")
        String username,

        @NotBlank(message = "Haslo nie moze byc puste")
        String password
) {
}
