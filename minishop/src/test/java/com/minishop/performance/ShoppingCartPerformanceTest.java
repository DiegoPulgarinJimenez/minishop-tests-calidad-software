package com.minishop.performance;

import com.minishop.cart.Product;
import com.minishop.cart.ShoppingCart;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTimeout;

/**
 * Pruebas de rendimiento del carrito de compras.
 * Se ejecutan por separado con: ./gradlew performanceTest
 */
@Tag("performance")
@DisplayName("ShoppingCart - Performance")
class ShoppingCartPerformanceTest {

    private static final int TOTAL_PRODUCTS = 10_000;

    @Test
    @DisplayName("Debe agregar 10,000 productos distintos en menos de 1 segundo")
    void shouldAddManyProductsQuickly() {
        // Arrange
        ShoppingCart cart = new ShoppingCart();
        List<Product> products = generateProducts(TOTAL_PRODUCTS);

        // Act & Assert
        assertTimeout(Duration.ofSeconds(1), () -> {
            for (Product product : products) {
                cart.addProduct(product, 1);
            }
        });
    }

    @Test
    @DisplayName("Debe calcular el total de un carrito grande de forma rápida y consistente")
    void shouldCalculateTotalForLargeCartQuickly() {
        // Arrange
        ShoppingCart cart = new ShoppingCart();
        List<Product> products = generateProducts(TOTAL_PRODUCTS);
        for (Product product : products) {
            cart.addProduct(product, 1);
        }
        cart.applyDiscountCode("SAVE10");

        // Act
        long start = System.nanoTime();
        BigDecimal total = cart.getTotal();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        // Assert / Reporte
        System.out.printf(
                "[Performance] Total calculado sobre %d productos en %d ms. Total: %s%n",
                TOTAL_PRODUCTS, elapsedMs, total);
        assertTimeout(Duration.ofMillis(200), cart::getTotal);
    }

    private List<Product> generateProducts(int amount) {
        List<Product> products = new ArrayList<>(amount);
        for (int i = 0; i < amount; i++) {
            products.add(new Product(
                    "SKU-" + i,
                    "Producto " + i,
                    new BigDecimal("9.99"),
                    5)); // stock suficiente para agregar 1 unidad cada uno
        }
        return products;
    }
}
