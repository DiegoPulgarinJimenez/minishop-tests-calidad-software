package com.minishop;

import com.minishop.auth.PasswordValidator;
import com.minishop.cart.InsufficientStockException;
import com.minishop.cart.Product;
import com.minishop.cart.ShoppingCart;

import java.math.BigDecimal;

/**
 * Demo por consola de los dos módulos de MiniShop.
 * Ejecutar con: ./gradlew run  (o .\gradlew.bat run en Windows)
 */
public class Main {

    public static void main(String[] args) {
        demoPasswordValidator();
        System.out.println();
        demoShoppingCart();
    }

    private static void demoPasswordValidator() {
        System.out.println("=== Validador de contraseñas ===");
        PasswordValidator validator = new PasswordValidator();

        String[] passwords = {
                "Segura#123",      // válida
                "corta1!",         // muy corta
                "sinmayuscula1!",  // sin mayúscula
                "SinDigitos!",     // sin dígito
                "SinEspecial123",  // sin carácter especial
                "Con Espacio1!"    // tiene espacio
        };

        for (String password : passwords) {
            boolean valid = validator.isValid(password);
            System.out.printf("  \"%s\" -> %s%n", password, valid ? "VÁLIDA" : "inválida");
        }
    }

    private static void demoShoppingCart() {
        System.out.println("=== Carrito de compras ===");

        Product laptop = new Product("P1", "Laptop", new BigDecimal("1000.00"), 5);
        Product mouse = new Product("P2", "Mouse", new BigDecimal("20.00"), 10);

        ShoppingCart cart = new ShoppingCart();
        cart.addProduct(laptop, 1);
        cart.addProduct(mouse, 3);

        System.out.printf("  Subtotal: %s%n", cart.getSubtotal());

        cart.applyDiscountCode("SAVE10");
        System.out.printf("  Descuento aplicado (SAVE10): -%s%n", cart.getDiscountAmount());
        System.out.printf("  Total a pagar: %s%n", cart.getTotal());

        System.out.printf("  Stock restante de Laptop: %d%n", laptop.getStock());
        System.out.printf("  Stock restante de Mouse: %d%n", mouse.getStock());

        // Ejemplo de validación de stock insuficiente
        try {
            cart.addProduct(laptop, 10);
        } catch (InsufficientStockException e) {
            System.out.println("  Error esperado al pedir más stock del disponible: " + e.getMessage());
        }

        cart.checkout();
        System.out.println("  Checkout realizado. Carrito vacío: " + cart.isEmpty());
    }
}
