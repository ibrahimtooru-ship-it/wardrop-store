package kz.wardrop.domain.entity;

import kz.wardrop.domain.exception.OutOfStockException;

import java.util.Objects;

/**
 * Товар (из первого проекта). Абстрактный класс: конкретные товары —
 * TShirt, Jeans, Jacket и Hoodie.
 */
public abstract class Product {
    private int id;
    private String name;
    private double price;
    private int stock;
    private String size;

    protected Product(int id, String name, double price, int stock, String size) {
        this.id = id;
        setName(name);
        setPrice(price);
        setStock(stock);
        setSize(size);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название товара не может быть пустым.");
        }
        this.name = name.trim();
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Цена должна быть больше 0.");
        }
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Остаток не может быть отрицательным.");
        }
        this.stock = stock;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        if (size == null || size.trim().isEmpty()) {
            throw new IllegalArgumentException("Размер не может быть пустым.");
        }
        this.size = size.trim();
    }

    public void reduceStock(int quantity) throws OutOfStockException {
        if (quantity > stock) {
            throw new OutOfStockException(name, stock);
        }
        stock -= quantity;
    }

    public void increaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество должно быть больше 0.");
        }
        stock += quantity;
    }

    public String getCategory() {
        return getType().getTitle();
    }

    // Каждый тип одежды реализует эти методы по-своему (полиморфизм)
    public abstract ProductType getType();

    public abstract String getCareInstructions();

    public abstract String getFeature();

    // Товары равны, если у них одинаковый id: нужно для HashSet и HashMap
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product)) return false;
        return id == ((Product) o).id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name;
    }
}
