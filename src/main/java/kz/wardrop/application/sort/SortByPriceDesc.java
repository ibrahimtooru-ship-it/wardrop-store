package kz.wardrop.application.sort;

import kz.wardrop.domain.entity.Product;

import java.util.Comparator;
import java.util.List;

public class SortByPriceDesc implements SortStrategy {
    @Override
    public void sort(List<Product> products) {
        products.sort(Comparator.comparingDouble(Product::getPrice).reversed());
    }

    @Override
    public String getName() {
        return "Сначала дорогие";
    }

    @Override
    public String toString() {
        return getName();
    }
}
