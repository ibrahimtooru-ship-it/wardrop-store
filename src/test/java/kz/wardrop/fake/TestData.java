package kz.wardrop.fake;

import kz.wardrop.domain.entity.Hoodie;
import kz.wardrop.domain.entity.Jacket;
import kz.wardrop.domain.entity.Jeans;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.entity.TShirt;

/** Тестовые товары — те же, что в sql/wardrop_store.sql. */
public final class TestData {
    private TestData() {
    }

    public static void fill(InMemoryProductRepository repository) {
        Product[] products = {
                new TShirt(0, "Футболка Graffiti", 9990, 40, "M", false),
                new TShirt(0, "Лонгслив Basic", 11990, 25, "L", true),
                new Jeans(0, "Карго Wide Leg", 19990, 20, "M", "wide"),
                new Jeans(0, "Джинсы Slim Blue", 22990, 15, "32", "slim"),
                new Jacket(0, "Бомбер Street Green", 39990, 8, "XL", false),
                new Jacket(0, "Ветровка Wardrop", 29990, 4, "L", true),
                new Hoodie(0, "Худи Oversize Black", 24990, 15, "L", true),
                new Hoodie(0, "Свитшот Basic Grey", 21990, 3, "M", false)
        };
        for (Product product : products) {
            repository.add(product);
        }
    }
}
