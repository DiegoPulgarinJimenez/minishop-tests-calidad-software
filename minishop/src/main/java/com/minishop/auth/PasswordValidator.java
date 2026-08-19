package com.minishop.auth;

import java.util.regex.Pattern;

/**
 * Valida contraseñas según reglas de seguridad básicas:
 * - Longitud mínima de 8 caracteres
 * - Al menos una letra mayúscula
 * - Al menos un dígito
 * - Al menos un carácter especial
 * - Sin espacios en blanco
 */
public class PasswordValidator {

    private static final int MIN_LENGTH = 8;

    private static final Pattern UPPERCASE = Pattern.compile(".*[A-Z].*");
    private static final Pattern DIGIT = Pattern.compile(".*\\d.*");
    private static final Pattern SPECIAL_CHAR =
            Pattern.compile(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*");
    private static final Pattern WHITESPACE = Pattern.compile(".*\\s.*");

    /**
     * Indica si la contraseña cumple con todas las reglas de seguridad.
     *
     * @param password contraseña a validar (puede ser null)
     * @return true si es válida, false en caso contrario
     */
    public boolean isValid(String password) {
        if (password == null || password.length() < MIN_LENGTH) {
            return false;
        }
        if (WHITESPACE.matcher(password).matches()) {
            return false;
        }
        return UPPERCASE.matcher(password).matches()
                && DIGIT.matcher(password).matches()
                && SPECIAL_CHAR.matcher(password).matches();
    }
}
