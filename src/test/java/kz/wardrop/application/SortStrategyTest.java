package kz.wardrop.application;

import kz.wardrop.application.sort.SortByName;
import kz.wardrop.application.sort.SortByPrice;
import kz.wardrop.application.sort.SortByPriceDesc;
import kz.wardrop.application.sort.SortByStock;
import kz.wardrop.application.sort.SortStrategy;
import kz.wardrop.domain.entity.Hoodie;
import kz.wardrop.domain.entity.Jacket;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.entity.TShirt;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Паттерн Strategy: сортировка каталога")
class SortStrategyTest {

    private List<Product> products() {
        return new ArrayList<>(List.of(
                new Jacket(1, "Ветровка", 29990, 4, "L", true),
                new TShirt(2, "Футболка", 9990, 40, "M", false),
                new Hoodie(3, "Худи", 24990, 15, "L", true)));
    }

    private List<String> sortedNames(SortStrategy strategy) {
        List<Product> list = products();
        strategy.sort(list);
        List<String> names = new ArrayList<>();
        for (Product p : list) {
            names.add(p.getName());
        }
        return names;
    }

    @Test
    @DisplayName("одна и та же операция — четыре разных алгоритма")
    void allStrategies() {
        assertEquals(List.of("Ветровка", "Футболка", "Худи"), sortedNames(new SortByName()));
        assertEquals(List.of("Футболка", "Худи", "Ветровка"), sortedNames(new SortByPrice()));
        assertEquals(List.of("Ветровка", "Худи", "Футболка"), sortedNames(new SortByPriceDesc()));
        assertEquals(List.of("Футболка", "Худи", "Ветровка"), sortedNames(new SortByStock()));
    }
}
