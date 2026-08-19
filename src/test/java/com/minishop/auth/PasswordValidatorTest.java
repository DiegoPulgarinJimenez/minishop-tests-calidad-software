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
    @DisplayName("Contrasenas validas")
    class ValidPasswords {

        @Test
        @DisplayName("Debe aceptar una contrasena que cumple todas las reglas")
        void shouldAcceptPasswordMeetingAllRules() {
            // Arrange
            String password = "Segura#123";

            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertTrue(result);
        }

        @ParameterizedTest(name = "\"{0}\" debe ser valida")
        @ValueSource(strings = {
                "Abcdefg1!",
                "MiClave#2024",
                "Test1234$",
                "Str0ng&Pass"
        })
        @DisplayName("Debe aceptar varias contrasenas que cumplen las reglas")
        void shouldAcceptMultipleValidPasswords(String password) {
            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertTrue(result, "Se esperaba que \"" + password + "\" fuera valida");
        }

        @Test
        @DisplayName("Debe aceptar una contrasena sin minusculas (esa regla no esta definida)")
        void shouldAcceptPasswordWithoutLowercase() {
            // Arrange: el validador exige mayuscula + digito + especial + longitud,
            // pero NO exige minuscula. "SINMINUSCULAS1!" cumple las 4 reglas reales.
            String password = "SINMINUSCULAS1!";

            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertTrue(result);
        }
    }

    @Nested
    @DisplayName("Contrasenas invalidas")
    class InvalidPasswords {

        @Test
        @DisplayName("Debe rechazar una contrasena demasiado corta")
        void shouldRejectPasswordTooShort() {
            // Arrange
            String password = "Ab1!";

            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertFalse(result);
        }

        @Test
        @DisplayName("Debe rechazar una contrasena sin mayusculas")
        void shouldRejectPasswordWithoutUppercase() {
            // Arrange
            String password = "sinmayuscula1!";

            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertFalse(result);
        }

        @Test
        @DisplayName("Debe rechazar una contrasena sin digitos")
        void shouldRejectPasswordWithoutDigit() {
            // Arrange
            String password = "SinDigitos!";

            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertFalse(result);
        }

        @Test
        @DisplayName("Debe rechazar una contrasena sin caracter especial")
        void shouldRejectPasswordWithoutSpecialChar() {
            // Arrange
            String password = "SinEspecial123";

            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertFalse(result);
        }

        @Test
        @DisplayName("Debe rechazar una contrasena con espacios")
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
        @DisplayName("Debe rechazar null, vacio y otros casos limite")
        void shouldRejectNullAndEdgeCases(String password) {
            // Act
            boolean result = validator.isValid(password);

            // Assert
            assertFalse(result);
        }
    }
}
