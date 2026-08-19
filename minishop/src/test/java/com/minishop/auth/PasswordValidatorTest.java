package com.minishop.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("PasswordValidator")
class PasswordValidatorTest {

    private PasswordValidator validator;

    @BeforeEach
    void setUp() {
        // Arrange (común a todos los tests de esta clase)
        validator = new PasswordValidator();
    }

    @Nested
    @DisplayName("Contraseñas válidas")
    class ValidPasswords {

        @Test
        @DisplayName("Debe aceptar una contraseña que cumple todas las reglas")
        void shouldAcceptPasswordMeetingAllRules() {
            // Arrange
            String password = "Segura#123";

            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertTrue(result);
        }

        @ParameterizedTest(name = "\"{0}\" debe ser válida")
        @ValueSource(strings = {
                "Abcdefg1!",
                "MiClave#2024",
                "Test1234$",
                "Str0ng&Pass"
        })
        @DisplayName("Debe aceptar varias contraseñas que cumplen las reglas")
        void shouldAcceptMultipleValidPasswords(String password) {
            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertTrue(result, "Se esperaba que \"" + password + "\" fuera válida");
        }

        @Test
        @DisplayName("Debe aceptar una contraseña sin minúsculas (esa regla no está definida)")
        void shouldAcceptPasswordWithoutLowercase() {
            // Arrange: el validador exige mayúscula + dígito + especial + longitud,
            // pero NO exige minúscula. "SINMINUSCULAS1!" cumple las 4 reglas reales.
            String password = "SINMINUSCULAS1!";

            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertTrue(result);
        }
    }

    @Nested
    @DisplayName("Contraseñas inválidas")
    class InvalidPasswords {

        @Test
        @DisplayName("Debe rechazar una contraseña demasiado corta")
        void shouldRejectPasswordTooShort() {
            // Arrange
            String password = "Ab1!";

            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertFalse(result);
        }

        @Test
        @DisplayName("Debe rechazar una contraseña sin mayúsculas")
        void shouldRejectPasswordWithoutUppercase() {
            // Arrange
            String password = "sinmayuscula1!";

            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertFalse(result);
        }

        @Test
        @DisplayName("Debe rechazar una contraseña sin dígitos")
        void shouldRejectPasswordWithoutDigit() {
            // Arrange
            String password = "SinDigitos!";

            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertFalse(result);
        }

        @Test
        @DisplayName("Debe rechazar una contraseña sin carácter especial")
        void shouldRejectPasswordWithoutSpecialChar() {
            // Arrange
            String password = "SinEspecial123";

            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertFalse(result);
        }

        @Test
        @DisplayName("Debe rechazar una contraseña con espacios")
        void shouldRejectPasswordWithWhitespace() {
            // Arrange
            String password = "Clave Con Espacio1!";

            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertFalse(result);
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"", "short1!", "todaminusculas1!", "12345678!"})
        @DisplayName("Debe rechazar null, vacío y otros casos límite")
        void shouldRejectNullAndEdgeCases(String password) {
            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertFalse(result);
        }
    }
}
