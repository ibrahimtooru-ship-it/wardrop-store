package kz.wardrop.domain.entity;

/** Позиция корзины или заказа (из первого проекта). */
public class CartItem {
    // Агрегация: позиция ссылается на товар, но товар существует и без неё (он лежит в каталоге)
    private final Product product;
    private int quantity;
    private final double price;

    public CartItem(Product product, int quantity) {
        this(product, quantity, product.getPrice());
    }

    /** Для позиций сохранённого заказа: цена фиксируется на момент покупки. */
    public CartItem(Product product, int quantity, double price) {
        this.product = product;
        this.quantity = quantity;
        this.price = price;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public double getTotal() {
        return price * quantity;
    }

    @Override
    public String toString() {
        return product.getName() + " (" + product.getSize() + ") × " + quantity;
    }
}
