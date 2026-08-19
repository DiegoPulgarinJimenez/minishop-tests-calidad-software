package com.minishop.cart;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Carrito de compras en memoria. Soporta:
 * - Agregar/quitar productos, validando stock disponible.
 * - Aplicar un código de descuento (porcentaje sobre el subtotal).
 * - Calcular subtotal, descuento y total.
 * - Finalizar la compra (checkout).
 */
public class ShoppingCart {

    private static final Map<String, BigDecimal> DISCOUNT_CODES = Map.of(
            "SAVE10", new BigDecimal("0.10"),
            "SAVE20", new BigDecimal("0.20"),
            "WELCOME5", new BigDecimal("0.05")
    );

    private final Map<String, CartItem> items = new LinkedHashMap<>();
    private String appliedDiscountCode;

    /**
     * Agrega una cantidad de un producto al carrito.
     * Si el producto ya estaba en el carrito, suma la cantidad.
     *
     * @throws IllegalArgumentException     si el producto es null o la cantidad no es positiva
     * @throws InsufficientStockException si no hay stock suficiente
     */
    public void addProduct(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }

        product.reduceStock(quantity);

        CartItem existing = items.get(product.getId());
        if (existing != null) {
            existing.increaseQuantity(quantity);
        } else {
            items.put(product.getId(), new CartItem(product, quantity));
        }
    }

    /**
     * Quita por completo un producto del carrito y restaura su stock.
     */
    public void removeProduct(String productId) {
        CartItem item = items.remove(productId);
        if (item != null) {
            item.getProduct().increaseStock(item.getQuantity());
        }
    }

    /**
     * Reduce la cantidad de un producto en el carrito. Si la cantidad
     * a quitar es mayor o igual a la que hay, el producto se elimina.
     */
    public void removeProduct(String productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero");
        }
        CartItem item = items.get(productId);
        if (item == null) {
            return;
        }
        if (quantity >= item.getQuantity()) {
            removeProduct(productId);
        } else {
            item.getProduct().increaseStock(quantity);
            item.setQuantity(item.getQuantity() - quantity);
        }
    }

    public Collection<CartItem> getItems() {
        return items.values();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int size() {
        return items.size();
    }

    /**
     * Suma de los subtotales de todos los productos, sin aplicar descuento.
     */
    public BigDecimal getSubtotal() {
        return items.values().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Aplica un código de descuento válido. Reemplaza cualquier
     * descuento aplicado previamente.
     *
     * @throws IllegalArgumentException si el código no existe
     */
    public void applyDiscountCode(String code) {
        if (code == null || !DISCOUNT_CODES.containsKey(code)) {
            throw new IllegalArgumentException("Código de descuento inválido: " + code);
        }
        this.appliedDiscountCode = code;
    }

    public void removeDiscount() {
        this.appliedDiscountCode = null;
    }

    public boolean hasDiscountApplied() {
        return appliedDiscountCode != null;
    }

    /**
     * Código de descuento actualmente aplicado, o null si no hay ninguno.
     */
    public String getAppliedDiscountCode() {
        return appliedDiscountCode;
    }

    /**
     * Códigos de descuento válidos que el carrito acepta.
     */
    public static java.util.Set<String> getAvailableDiscountCodes() {
        return DISCOUNT_CODES.keySet();
    }

    /**
     * Monto de descuento en dinero, redondeado a 2 decimales.
     */
    public BigDecimal getDiscountAmount() {
        if (appliedDiscountCode == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal rate = DISCOUNT_CODES.get(appliedDiscountCode);
        return getSubtotal().multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Subtotal menos el descuento aplicado (si hay alguno).
     */
    public BigDecimal getTotal() {
        return getSubtotal().subtract(getDiscountAmount()).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Finaliza la compra: vacía el carrito y limpia el descuento aplicado.
     *
     * @throws IllegalStateException si el carrito está vacío
     */
    public void checkout() {
        if (isEmpty()) {
            throw new IllegalStateException("No se puede finalizar la compra con el carrito vacío");
        }
        items.clear();
        appliedDiscountCode = null;
    }
}
