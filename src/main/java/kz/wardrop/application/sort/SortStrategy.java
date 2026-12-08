package kz.wardrop.application.sort;

import kz.wardrop.domain.entity.Product;

import java.util.List;

/** Стратегия сортировки каталога (паттерн Strategy, тема 8). */
public interface SortStrategy {
    void sort(List<Product> products);

    String getName();
}
