package kz.wardrop.application.sort;

import kz.wardrop.domain.entity.Product;

import java.util.Comparator;
import java.util.List;

/** Новая стратегия: добавлена отдельным классом, StoreService не менялся (OCP). */
public class SortByStock implements SortStrategy {
    @Override
    public void sort(List<Product> products) {
        products.sort(Comparator.comparingInt(Product::getStock).reversed());
    }

    @Override
    public String getName() {
        return "Больше в наличии";
    }

    @Override
    public String toString() {
        return getName();
    }
}
