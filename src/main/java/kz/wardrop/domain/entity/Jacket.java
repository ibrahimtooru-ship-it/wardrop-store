package kz.wardrop.domain.entity;

/** Куртка (из первого проекта). */
public class Jacket extends Product {
    private final boolean waterproof;

    public Jacket(int id, String name, double price, int stock, String size, boolean waterproof) {
        super(id, name, price, stock, size);
        this.waterproof = waterproof;
    }

    public boolean isWaterproof() {
        return waterproof;
    }

    @Override
    public ProductType getType() {
        return ProductType.JACKET;
    }

    @Override
    public String getCareInstructions() {
        return "Только сухая чистка.";
    }

    @Override
    public String getFeature() {
        return waterproof ? "водонепроницаемая" : "без водозащиты";
    }
}
