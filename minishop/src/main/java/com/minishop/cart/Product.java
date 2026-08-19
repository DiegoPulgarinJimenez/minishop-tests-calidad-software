package com.minishop.cart;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Representa un producto disponible en la tienda, con su propio
 * control de stock. El stock se reduce cuando el producto se agrega
 * a un carrito y se restaura si se elimina del carrito.
 */
public class Product {

    private final String id;
    private final String name;
    private final BigDecimal price;
    private int stock;

    public Product(String id, String name, BigDecimal price, int stock) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El id del producto no puede estar vacío");
        }
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    /**
     * Reduce el stock disponible. Lanza InsufficientStockException
     * si no hay suficiente stock para cubrir la cantidad solicitada.
     */
    void reduceStock(int quantity) {
        if (quantity > stock) {
            throw new InsufficientStockException(
                    "Stock insuficiente para \"" + name + "\". Disponible: "
                            + stock + ", solicitado: " + quantity);
        }
        stock -= quantity;
    }

    /**
     * Restaura stock, típicamente cuando un producto se quita del carrito.
     */
    void increaseStock(int quantity) {
        stock += quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product)) return false;
        Product product = (Product) o;
        return Objects.equals(id, product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
