package com.minishop.cart;

/**
 * Se lanza cuando se intenta agregar al carrito una cantidad
 * mayor a la disponible en el stock del producto.
 */
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String message) {
        super(message);
    }
}
