package kz.wardrop.domain.entity;

/** Тип товара — соответствует наследнику класса Product. */
public enum ProductType {
    TSHIRT("Футболки"),
    JEANS("Джинсы"),
    JACKET("Куртки"),
    HOODIE("Худи");

    private final String title;

    ProductType(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    @Override
    public String toString() {
        return title;
    }
}
