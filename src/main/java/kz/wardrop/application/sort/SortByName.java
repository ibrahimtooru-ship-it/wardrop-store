package kz.wardrop.application.sort;

import kz.wardrop.domain.entity.Product;

import java.util.Comparator;
import java.util.List;

public class SortByName implements SortStrategy {
    @Override
    public void sort(List<Product> products) {
        products.sort(Comparator.comparing(Product::getName));
    }

    @Override
    public String getName() {
        return "По названию (А–Я)";
    }

    @Override
    public String toString() {
        return getName();
    }
}
