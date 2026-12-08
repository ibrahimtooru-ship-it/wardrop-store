package kz.wardrop.domain.entity;

/** Джинсы (из первого проекта). */
public class Jeans extends Product {
    private final String fit;

    public Jeans(int id, String name, double price, int stock, String size, String fit) {
        super(id, name, price, stock, size);
        this.fit = fit == null || fit.isBlank() ? "regular" : fit;
    }

    public String getFit() {
        return fit;
    }

    @Override
    public ProductType getType() {
        return ProductType.JEANS;
    }

    @Override
    public String getCareInstructions() {
        return "Стирать наизнанку при 40°C, не сушить в машине.";
    }

    @Override
    public String getFeature() {
        return "посадка: " + fit;
    }
}
