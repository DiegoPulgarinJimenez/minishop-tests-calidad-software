package com.minishop.cart;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("ShoppingCart")
class ShoppingCartTest {

    private ShoppingCart cart;
    private Product laptop;
    private Product mouse;

    @BeforeEach
    void setUp() {
        // Arrange (común a todos los tests)
        cart = new ShoppingCart();
        laptop = new Product("P1", "Laptop", new BigDecimal("1000.00"), 5);
        mouse = new Product("P2", "Mouse", new BigDecimal("20.00"), 10);
    }

    @Nested
    @DisplayName("Agregar y quitar productos")
    class AddAndRemoveProducts {

        @Test
        @DisplayName("Debe agregar un producto y reflejarlo en el subtotal")
        void shouldAddProductAndUpdateSubtotal() {
            // Arrange
            int quantity = 2;

            // Act
            cart.addProduct(laptop, quantity);

            // Assert
            assertEquals(1, cart.size());
            assertEquals(new BigDecimal("2000.00"), cart.getSubtotal());
        }

        @Test
        @DisplayName("Debe sumar la cantidad si el producto ya estaba en el carrito")
        void shouldAccumulateQuantityForSameProduct() {
            // Arrange
            cart.addProduct(mouse, 2);

            // Act
            cart.addProduct(mouse, 3);

            // Assert
            assertEquals(1, cart.size());
            assertEquals(5, cart.getItems().iterator().next().getQuantity());
        }

        @Test
        @DisplayName("Debe reducir el stock del producto al agregarlo")
        void shouldReduceProductStockWhenAdded() {
            // Arrange
            int initialStock = laptop.getStock();

            // Act
            cart.addProduct(laptop, 2);

            // Assert
            assertEquals(initialStock - 2, laptop.getStock());
        }

        @Test
        @DisplayName("Debe lanzar excepcion si la cantidad supera el stock disponible")
        void shouldThrowWhenQuantityExceedsStock() {
            // Arrange
            int quantityGreaterThanStock = laptop.getStock() + 1;

            // Act & Assert
            assertThrows(InsufficientStockException.class,
                    () -> cart.addProduct(laptop, quantityGreaterThanStock));
        }

        @Test
        @DisplayName("Debe lanzar excepcion al agregar cantidad negativa o cero")
        void shouldThrowWhenQuantityIsNotPositive() {
            // Arrange & Act & Assert
            assertThrows(IllegalArgumentException.class, () -> cart.addProduct(laptop, 0));
            assertThrows(IllegalArgumentException.class, () -> cart.addProduct(laptop, -1));
        }

        @Test
        @DisplayName("Debe lanzar excepcion al agregar un producto nulo")
        void shouldThrowWhenProductIsNull() {
            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> cart.addProduct(null, 1));
        }

        @Test
        @DisplayName("Debe quitar un producto por completo y restaurar su stock")
        void shouldRemoveProductAndRestoreStock() {
            // Arrange
            int initialStock = mouse.getStock();
            cart.addProduct(mouse, 4);

            // Act
            cart.removeProduct(mouse.getId());

            // Assert
            assertTrue(cart.isEmpty());
            assertEquals(initialStock, mouse.getStock());
        }

        @Test
        @DisplayName("Debe reducir parcialmente la cantidad de un producto")
        void shouldPartiallyRemoveProductQuantity() {
            // Arrange
            cart.addProduct(mouse, 5);

            // Act
            cart.removeProduct(mouse.getId(), 2);

            // Assert
            assertEquals(3, cart.getItems().iterator().next().getQuantity());
            assertEquals(mouse.getStock(), 10 - 3);
        }
    }

    @Nested
    @DisplayName("Descuentos")
    class Discounts {

        @Test
        @DisplayName("Debe aplicar un codigo de descuento valido y reducir el total")
        void shouldApplyValidDiscountCode() {
            // Arrange
            cart.addProduct(laptop, 1); // subtotal = 1000.00

            // Act
            cart.applyDiscountCode("SAVE10");

            // Assert
            assertEquals(new BigDecimal("100.00"), cart.getDiscountAmount());
            assertEquals(new BigDecimal("900.00"), cart.getTotal());
        }

        @Test
        @DisplayName("Debe lanzar excepcion con un codigo de descuento invalido")
        void shouldThrowWithInvalidDiscountCode() {
            // Arrange
            cart.addProduct(laptop, 1);

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> cart.applyDiscountCode("NOEXISTE"));
        }

        @Test
        @DisplayName("El total debe ser igual al subtotal si no hay descuento aplicado")
        void shouldEqualSubtotalWhenNoDiscountApplied() {
            // Arrange
            cart.addProduct(mouse, 2); // subtotal = 40.00

            // Act
            BigDecimal total = cart.getTotal();

            // Assert
            assertEquals(cart.getSubtotal(), total);
        }

        @Test
        @DisplayName("Debe exponer el codigo de descuento actualmente aplicado")
        void shouldExposeAppliedDiscountCode() {
            // Arrange
            cart.addProduct(mouse, 1);

            // Act
            cart.applyDiscountCode("WELCOME5");

            // Assert
            assertEquals("WELCOME5", cart.getAppliedDiscountCode());
        }

        @Test
        @DisplayName("Debe poder remover un descuento previamente aplicado")
        void shouldRemoveAppliedDiscount() {
            // Arrange
            cart.addProduct(laptop, 1);
            cart.applyDiscountCode("SAVE20");

            // Act
            cart.removeDiscount();

            // Assert
            assertFalse(cart.hasDiscountApplied());
            assertEquals(cart.getSubtotal(), cart.getTotal());
        }
    }

    @Nested
    @DisplayName("Checkout")
    class Checkout {

        @Test
        @DisplayName("Debe vaciar el carrito y limpiar el descuento tras el checkout")
        void shouldClearCartAfterCheckout() {
            // Arrange
            cart.addProduct(laptop, 1);
            cart.applyDiscountCode("SAVE10");

            // Act
            cart.checkout();

            // Assert
            assertTrue(cart.isEmpty());
            assertFalse(cart.hasDiscountApplied());
        }

        @Test
        @DisplayName("Debe lanzar excepcion si se intenta hacer checkout con el carrito vacio")
        void shouldThrowWhenCheckoutWithEmptyCart() {
            // Act & Assert
            assertThrows(IllegalStateException.class, () -> cart.checkout());
        }
    }
}
