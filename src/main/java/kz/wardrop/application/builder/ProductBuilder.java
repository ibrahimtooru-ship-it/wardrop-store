package kz.wardrop.application.builder;

import kz.wardrop.domain.entity.Hoodie;
import kz.wardrop.domain.entity.Jacket;
import kz.wardrop.domain.entity.Jeans;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.entity.ProductType;
import kz.wardrop.domain.entity.TShirt;

/**
 * Паттерн Builder. У товара много полей, а часть из них нужна только одному типу
 * (рукав — футболке, посадка — джинсам, водозащита — куртке, капюшон — худи).
 * Builder собирает товар по шагам и в build() создаёт нужный класс-наследник.
 * Используется формой добавления товара и при чтении товаров из базы.
 */
public class ProductBuilder {
    private int id;
    private ProductType type;
    private String name;
    private String size;
    private double price;
    private int stock;
    private boolean longSleeve;
    private String fit = "regular";
    private boolean waterproof;
    private boolean hasHood = true;

    public ProductBuilder id(int id) {
        this.id = id;
        return this;
    }

    public ProductBuilder type(ProductType type) {
        this.type = type;
        return this;
    }

    public ProductBuilder name(String name) {
        this.name = name;
        return this;
    }

    public ProductBuilder size(String size) {
        this.size = size;
        return this;
    }

    public ProductBuilder price(double price) {
        this.price = price;
        return this;
    }

    public ProductBuilder stock(int stock) {
        this.stock = stock;
        return this;
    }

    public ProductBuilder longSleeve(boolean longSleeve) {
        this.longSleeve = longSleeve;
        return this;
    }

    public ProductBuilder fit(String fit) {
        this.fit = fit;
        return this;
    }

    public ProductBuilder waterproof(boolean waterproof) {
        this.waterproof = waterproof;
        return this;
    }

    public ProductBuilder hasHood(boolean hasHood) {
        this.hasHood = hasHood;
        return this;
    }

    public Product build() {
        if (type == null) {
            throw new IllegalArgumentException("Не выбран тип товара.");
        }
        // Проверки полей выполняют конструктор и сеттеры Product
        switch (type) {
            case TSHIRT:
                return new TShirt(id, name, price, stock, size, longSleeve);
            case JEANS:
                return new Jeans(id, name, price, stock, size, fit);
            case JACKET:
                return new Jacket(id, name, price, stock, size, waterproof);
            case HOODIE:
                return new Hoodie(id, name, price, stock, size, hasHood);
            default:
                throw new IllegalArgumentException("Неизвестный тип товара: " + type);
        }
    }
}
