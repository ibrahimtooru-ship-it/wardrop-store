package kz.wardrop.domain;

import kz.wardrop.domain.entity.Cart;
import kz.wardrop.domain.entity.Jeans;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.entity.TShirt;
import kz.wardrop.domain.exception.OutOfStockException;
import kz.wardrop.domain.exception.StoreException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Корзина (Cart)")
class CartTest {
    private Cart cart;
    private Product tshirt;
    private Product jeans;

    @BeforeEach
    void setUp() {
        cart = new Cart();
        tshirt = new TShirt(1, "Футболка Graffiti", 9990, 40, "M", false);
        jeans = new Jeans(2, "Карго Wide Leg", 19990, 2, "M", "wide");
    }

    @Test
    @DisplayName("добавление товара и подсчёт суммы")
    void addItemAndTotal() throws StoreException {
        cart.addItem(tshirt, 2);
        cart.addItem(jeans, 1);
        assertEquals(2, cart.getItems().size());
        assertEquals(3, cart.getItemCount());
        assertEquals(2 * 9990 + 19990, cart.getTotal(), 0.001);
    }

    @Test
    @DisplayName("повторное добавление того же товара увеличивает количество")
    void sameProductIsMerged() throws StoreException {
        cart.addItem(tshirt, 1);
        cart.addItem(tshirt, 3);
        assertEquals(1, cart.getItems().size());
        assertEquals(4, cart.getItems().get(0).getQuantity());
    }

    @Test
    @DisplayName("больше, чем есть на складе, — OutOfStockException")
    void outOfStock() {
        OutOfStockException e = assertThrows(OutOfStockException.class, () -> cart.addItem(jeans, 5));
        assertTrue(e.getMessage().contains("В наличии: 2"));
        assertTrue(cart.isEmpty());
    }

    @Test
    @DisplayName("количество 0 или меньше — StoreException")
    void wrongQuantity() {
        assertThrows(StoreException.class, () -> cart.addItem(tshirt, 0));
        assertThrows(StoreException.class, () -> cart.addItem(tshirt, -1));
    }

    @Test
    @DisplayName("изменение количества и удаление через Iterator")
    void updateAndRemove() throws StoreException {
        cart.addItem(tshirt, 1);
        cart.addItem(jeans, 1);
        cart.updateQuantity(1, 5);
        assertEquals(5, cart.getItems().get(0).getQuantity());
        assertTrue(cart.removeItem(1));
        assertFalse(cart.removeItem(99));
        assertEquals(1, cart.getItems().size());
        assertThrows(StoreException.class, () -> cart.updateQuantity(99, 1));
    }

    @Test
    @DisplayName("список позиций нельзя изменить снаружи (инкапсуляция)")
    void itemsAreReadOnly() throws StoreException {
        cart.addItem(tshirt, 1);
        assertThrows(UnsupportedOperationException.class, () -> cart.getItems().clear());
    }

    @Test
    @DisplayName("Observer: слушатель узнаёт о каждом изменении корзины")
    void listenerIsNotified() throws StoreException {
        int[] calls = {0};
        cart.addListener(c -> calls[0]++);
        cart.addItem(tshirt, 1);
        cart.updateQuantity(1, 2);
        cart.removeItem(1);
        cart.clear();
        assertEquals(4, calls[0]);
    }
}
