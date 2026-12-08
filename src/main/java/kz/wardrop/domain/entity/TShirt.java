package kz.wardrop.domain.entity;

/** Футболка (из первого проекта). */
public class TShirt extends Product {
    private final boolean longSleeve;

    public TShirt(int id, String name, double price, int stock, String size, boolean longSleeve) {
        super(id, name, price, stock, size);
        this.longSleeve = longSleeve;
    }

    public boolean isLongSleeve() {
        return longSleeve;
    }

    @Override
    public ProductType getType() {
        return ProductType.TSHIRT;
    }

    @Override
    public String getCareInstructions() {
        return "Машинная стирка при 30°C, не отбеливать.";
    }

    @Override
    public String getFeature() {
        return longSleeve ? "длинный рукав" : "короткий рукав";
    }
}
