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
        validator = new PasswordValidator();
    }

    @Nested
    @DisplayName("Contrasenas validas")
    class ValidPasswords {

        @Test
        @DisplayName("Debe aceptar una contrasena que cumple todas las reglas")
        void shouldAcceptPasswordMeetingAllRules() {
            String password = "Segura#123";

            boolean result = validator.isValid(password);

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
            boolean result = validator.isValid(password);

            assertTrue(result, "Se esperaba que \"" + password + "\" fuera valida");
        }

        @Test
        @DisplayName("Debe aceptar una contrasena sin minusculas (esa regla no esta definida)")
        void shouldAcceptPasswordWithoutLowercase() {
            String password = "SINMINUSCULAS1!";

            boolean result = validator.isValid(password);

            assertTrue(result);
        }
    }

    @Nested
    @DisplayName("Contrasenas invalidas")
    class InvalidPasswords {

        @Test
        @DisplayName("Debe rechazar una contrasena demasiado corta")
        void shouldRejectPasswordTooShort() {
            String password = "Ab1!";

            boolean result = validator.isValid(password);

            assertFalse(result);
        }

        @Test
        @DisplayName("Debe rechazar una contrasena sin mayusculas")
        void shouldRejectPasswordWithoutUppercase() {
            String password = "sinmayuscula1!";

            boolean result = validator.isValid(password);

            assertFalse(result);
        }

        @Test
        @DisplayName("Debe rechazar una contrasena sin digitos")
        void shouldRejectPasswordWithoutDigit() {
            String password = "SinDigitos!";

            boolean result = validator.isValid(password);

            assertFalse(result);
        }

        @Test
        @DisplayName("Debe rechazar una contrasena sin caracter especial")
        void shouldRejectPasswordWithoutSpecialChar() {
            String password = "SinEspecial123";

            boolean result = validator.isValid(password);

            assertFalse(result);
        }

        @Test
        @DisplayName("Debe rechazar una contrasena con espacios")
        void shouldRejectPasswordWithWhitespace() {
            String password = "Clave Con Espacio1!";


            boolean result = validator.isValid(password);


            assertFalse(result);
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"", "short1!", "todaminusculas1!", "12345678!"})
        @DisplayName("Debe rechazar null, vacio y otros casos limite")
        void shouldRejectNullAndEdgeCases(String password) {
            boolean result = validator.isValid(password);

            assertFalse(result);
        }
    }
}
