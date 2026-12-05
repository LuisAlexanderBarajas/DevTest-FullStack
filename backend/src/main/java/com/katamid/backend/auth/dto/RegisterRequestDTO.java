package com.katamid.backend.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequestDTO(
	@NotBlank(message = "El nombre de usuario es obligatorio.")
	@Size(min = 4, message = "El nombre de usuario debe tener al menos 4 caracteres.")
	@Pattern(regexp = "^[a-zA-Z0-9]+$", message = "El nombre de usuario solo puede contener letras y números.")
	String username,
	@NotBlank(message = "La contraseña es obligatoria.")
	@Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres.")
	@Pattern(regexp = "(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9]).*", message = "La contraseña debe incluir minúsculas, mayúsculas y números.")
	String password,
	@NotBlank(message = "El correo electrónico es obligatorio.")
	@Email(message = "El correo electrónico no tiene un formato válido.")
	String email) {
}
