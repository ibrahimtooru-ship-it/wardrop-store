package kz.wardrop.application.sort;

import kz.wardrop.domain.entity.Product;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class SortByPrice implements SortStrategy {
    @Override
    public void sort(List<Product> products) {
        Collections.sort(products, Comparator.comparingDouble(Product::getPrice));
    }

    @Override
    public String getName() {
        return "Сначала дешёвые";
    }

    @Override
    public String toString() {
        return getName();
    }
}
