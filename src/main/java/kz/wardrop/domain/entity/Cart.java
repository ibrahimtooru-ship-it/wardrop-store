package kz.wardrop.domain.entity;

import kz.wardrop.domain.exception.OutOfStockException;
import kz.wardrop.domain.exception.StoreException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Корзина (из первого проекта).
 * Новое: корзина — субъект паттерна Observer и оповещает слушателей (окно, счётчик в меню).
 */
public class Cart {
    // Композиция: позиции создаются внутри корзины (addItem) и живут только в ней
    private final List<CartItem> items = new ArrayList<>();
    private final List<CartListener> listeners = new ArrayList<>();

    public void addListener(CartListener listener) {
        listeners.add(listener);
    }

    public void removeListener(CartListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (CartListener listener : listeners) {
            listener.onCartChanged(this);
        }
    }

    public void addItem(Product product, int quantity) throws StoreException {
        if (quantity <= 0) {
            throw new StoreException("Количество должно быть больше 0.");
        }
        for (CartItem item : items) {
            if (item.getProduct().getId() == product.getId()) {
                int newQuantity = item.getQuantity() + quantity;
                if (newQuantity > product.getStock()) {
                    throw new OutOfStockException(product.getName(), product.getStock());
                }
                item.setQuantity(newQuantity);
                notifyListeners();
                return;
            }
        }
        if (quantity > product.getStock()) {
            throw new OutOfStockException(product.getName(), product.getStock());
        }
        items.add(new CartItem(product, quantity));
        notifyListeners();
    }

    public void updateQuantity(int productId, int quantity) throws StoreException {
        for (CartItem item : items) {
            if (item.getProduct().getId() == productId) {
                if (quantity <= 0) {
                    throw new StoreException("Количество должно быть больше 0.");
                }
                if (quantity > item.getProduct().getStock()) {
                    throw new OutOfStockException(item.getProduct().getName(), item.getProduct().getStock());
                }
                item.setQuantity(quantity);
                notifyListeners();
                return;
            }
        }
        throw new StoreException("Товара нет в корзине.");
    }

    /** Удаление через Iterator: безопасно удаляет элемент во время перебора. */
    public boolean removeItem(int productId) {
        Iterator<CartItem> iterator = items.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getProduct().getId() == productId) {
                iterator.remove();
                notifyListeners();
                return true;
            }
        }
        return false;
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getItemCount() {
        int count = 0;
        for (CartItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }

    public double getTotal() {
        double total = 0;
        for (CartItem item : items) {
            total += item.getTotal();
        }
        return total;
    }

    public void clear() {
        items.clear();
        notifyListeners();
    }
}
