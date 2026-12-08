package kz.wardrop.domain.entity;

/**
 * Худи — новый тип товара. Добавлен новым классом-наследником
 * без изменения Product и других типов (принцип открытости/закрытости, OCP).
 */
public class Hoodie extends Product {
    private final boolean hasHood;

    public Hoodie(int id, String name, double price, int stock, String size, boolean hasHood) {
        super(id, name, price, stock, size);
        this.hasHood = hasHood;
    }

    public boolean hasHood() {
        return hasHood;
    }

    @Override
    public ProductType getType() {
        return ProductType.HOODIE;
    }

    @Override
    public String getCareInstructions() {
        return "Стирать при 30°C наизнанку, гладить без пара.";
    }

    @Override
    public String getFeature() {
        return hasHood ? "с капюшоном" : "без капюшона (свитшот)";
    }
}
