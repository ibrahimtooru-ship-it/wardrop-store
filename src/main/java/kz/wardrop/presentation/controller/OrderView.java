package kz.wardrop.presentation.controller;

import kz.wardrop.domain.entity.CartItem;
import kz.wardrop.domain.entity.Order;
import kz.wardrop.presentation.ui.Renderers;

/** HTML-описание заказа для окна «Состав заказа». */
public final class OrderView {

    private OrderView() {
    }

    public static String html(Order order) {
        StringBuilder sb = new StringBuilder("<html><body style='width:400px'>");
        sb.append("<b>").append(order.getCustomer().getFullName()).append("</b> · ")
                .append(order.getStatus().getTitle()).append("<br>")
                .append("<span style='color:#666C7A'>").append(order.getDetails()).append("</span><br><br>")
                .append("<table cellpadding='3'>");
        for (CartItem item : order.getItems()) {
            sb.append("<tr><td>").append(item.getProduct().getName()).append(" (").append(item.getProduct().getSize())
                    .append(")</td><td align='right'>").append(item.getQuantity()).append(" × ")
                    .append(Renderers.money(item.getPrice())).append("</td></tr>");
        }
        sb.append("</table><br>Подытог: ").append(Renderers.money(order.getSubtotal()));
        if (order.getDiscountRate() > 0) {
            sb.append("<br>Скидка ").append(Math.round(order.getDiscountRate() * 100)).append("%: −")
                    .append(Renderers.money(order.getSubtotal() - order.getTotal()));
        }
        sb.append("<br><b>Итого: ").append(Renderers.money(order.getTotal())).append("</b>");
        if (order.getPayment() != null) {
            sb.append("<br>Оплата: ").append(order.getPayment());
        }
        return sb.append("</body></html>").toString();
    }
}
