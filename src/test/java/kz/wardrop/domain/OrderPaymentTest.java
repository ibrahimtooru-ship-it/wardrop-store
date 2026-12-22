package kz.wardrop.domain;

import kz.wardrop.domain.entity.CartItem;
import kz.wardrop.domain.entity.Customer;
import kz.wardrop.domain.entity.Hoodie;
import kz.wardrop.domain.entity.Order;
import kz.wardrop.domain.entity.OrderStatus;
import kz.wardrop.domain.entity.Payment;
import kz.wardrop.domain.entity.PaymentMethod;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.exception.StoreException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Заказ и оплата (Order, Payment)")
class OrderPaymentTest {

    private Order newOrder() {
        Customer customer = new Customer(1, "aigerim", "hash", "salt", "Айгерим");
        Product hoodie = new Hoodie(7, "Худи Oversize Black", 24990, 15, "L", true);
        return new Order(customer, List.of(new CartItem(hoodie, 2)), "Алматы, Абая 52", "+77011112233");
    }

    @Test
    @DisplayName("новый заказ: статус NEW и скидка покупателя 5%")
    void discount() {
        Order order = newOrder();
        assertEquals(OrderStatus.NEW, order.getStatus());
        assertEquals(49980, order.getSubtotal(), 0.001);
        assertEquals(49980 * 0.95, order.getTotal(), 0.001);
    }

    @Test
    @DisplayName("оплата картой сохраняет только последние 4 цифры")
    void cardPayment() throws StoreException {
        Payment payment = new Payment(1000, PaymentMethod.CARD, "4111 1111 1111 1234");
        payment.process();
        assertTrue(payment.isPaid());
        assertEquals("1234", payment.getCardLast4());
    }

    @Test
    @DisplayName("неверный номер карты — StoreException")
    void wrongCard() {
        Payment payment = new Payment(1000, PaymentMethod.CARD, "1234");
        StoreException e = assertThrows(StoreException.class, payment::process);
        assertTrue(e.getMessage().contains("16 цифр"));
    }

    @Test
    @DisplayName("наличные не требуют номера карты")
    void cashPayment() throws StoreException {
        Payment payment = new Payment(1000, PaymentMethod.CASH, null);
        payment.process();
        assertTrue(payment.isPaid());
        assertNull(payment.getCardLast4());
    }

    @Test
    @DisplayName("повторная отмена заказа — StoreException")
    void cancelTwice() throws StoreException {
        Order order = newOrder();
        order.cancel();
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertThrows(StoreException.class, order::cancel);
    }
}
