package com.minishop.cart;

import java.math.BigDecimal;

/**
 * Representa una línea del carrito: un producto y la cantidad
 * que el usuario quiere comprar de él.
 */
public class CartItem {

    private final Product product;
    private int quantity;

    CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    void increaseQuantity(int amount) {
        this.quantity += amount;
    }

    void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /**
     * Precio unitario multiplicado por la cantidad.
     */
    public BigDecimal getSubtotal() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
