package com.minishop.performance;

import com.minishop.auth.PasswordValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTimeout;

/**
 * Pruebas de rendimiento del validador de contraseñas.
 * Se ejecutan por separado con: ./gradlew performanceTest
 */
@Tag("performance")
@DisplayName("PasswordValidator - Performance")
class PasswordValidatorPerformanceTest {

    private static final int TOTAL_PASSWORDS = 100_000;

    @Test
    @DisplayName("Debe validar 100,000 contraseñas en menos de 1 segundo")
    void shouldValidateManyPasswordsQuickly() {
        // Arrange
        PasswordValidator validator = new PasswordValidator();
        List<String> passwords = generatePasswords(TOTAL_PASSWORDS);

        // Act & Assert
        assertTimeout(Duration.ofSeconds(1), () -> {
            for (String password : passwords) {
                validator.isValid(password);
            }
        });
    }

    @Test
    @DisplayName("Debe medir y reportar el tiempo total de validación masiva")
    void shouldMeasureValidationThroughput() {
        // Arrange
        PasswordValidator validator = new PasswordValidator();
        List<String> passwords = generatePasswords(TOTAL_PASSWORDS);

        // Act
        long start = System.nanoTime();
        long validCount = passwords.stream().filter(validator::isValid).count();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        // Assert / Reporte
        System.out.printf(
                "[Performance] %d contraseñas validadas en %d ms (%d válidas). Promedio: %.4f ms/contraseña%n",
                TOTAL_PASSWORDS, elapsedMs, validCount, elapsedMs / (double) TOTAL_PASSWORDS);
    }

    private List<String> generatePasswords(int amount) {
        List<String> passwords = new ArrayList<>(amount);
        for (int i = 0; i < amount; i++) {
            // Alterna entre contraseñas válidas e inválidas para simular tráfico real
            if (i % 2 == 0) {
                passwords.add("Valida#" + i);
            } else {
                passwords.add("invalida" + i);
            }
        }
        return passwords;
    }
}
