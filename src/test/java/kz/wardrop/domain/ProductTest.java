package kz.wardrop.domain;

import kz.wardrop.application.builder.ProductBuilder;
import kz.wardrop.domain.entity.Hoodie;
import kz.wardrop.domain.entity.Jacket;
import kz.wardrop.domain.entity.Jeans;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.entity.ProductType;
import kz.wardrop.domain.entity.TShirt;
import kz.wardrop.domain.exception.OutOfStockException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Товары: наследование, полиморфизм, Builder")
class ProductTest {

    @Test
    @DisplayName("Builder создаёт нужный подкласс по типу")
    void builderCreatesSubclass() {
        Product tshirt = new ProductBuilder().type(ProductType.TSHIRT).name("Футболка").size("M")
                .price(9990).stock(10).longSleeve(true).build();
        Product jeans = new ProductBuilder().type(ProductType.JEANS).name("Джинсы").size("32")
                .price(22990).stock(5).fit("slim").build();
        Product jacket = new ProductBuilder().type(ProductType.JACKET).name("Ветровка").size("L")
                .price(29990).stock(4).waterproof(true).build();
        Product hoodie = new ProductBuilder().type(ProductType.HOODIE).name("Худи").size("L")
                .price(24990).stock(15).hasHood(true).build();
        assertInstanceOf(TShirt.class, tshirt);
        assertInstanceOf(Jeans.class, jeans);
        assertInstanceOf(Jacket.class, jacket);
        assertInstanceOf(Hoodie.class, hoodie);
    }

    @Test
    @DisplayName("полиморфизм: у каждого типа своя особенность и уход")
    void polymorphism() {
        List<Product> products = List.of(
                new TShirt(1, "Лонгслив", 11990, 25, "L", true),
                new Jeans(2, "Джинсы", 22990, 15, "32", "slim"),
                new Jacket(3, "Ветровка", 29990, 4, "L", true),
                new Hoodie(4, "Худи", 24990, 15, "L", true));
        for (Product product : products) {
            // Вызывается метод конкретного подкласса
            assertNotEquals("", product.getFeature());
            assertNotEquals("", product.getCareInstructions());
        }
        assertEquals(ProductType.HOODIE, products.get(3).getType());
    }

    @Test
    @DisplayName("инкапсуляция: сеттеры не дают записать неверные данные")
    void validation() {
        Product product = new TShirt(1, "Футболка", 9990, 10, "M", false);
        assertThrows(IllegalArgumentException.class, () -> product.setPrice(-5));
        assertThrows(IllegalArgumentException.class, () -> product.setStock(-1));
        assertThrows(IllegalArgumentException.class, () -> product.setName(" "));
    }

    @Test
    @DisplayName("списание со склада: больше остатка нельзя")
    void reduceStock() throws OutOfStockException {
        Product product = new Jacket(1, "Ветровка", 29990, 4, "L", true);
        product.reduceStock(3);
        assertEquals(1, product.getStock());
        assertThrows(OutOfStockException.class, () -> product.reduceStock(2));
        product.increaseStock(10);
        assertEquals(11, product.getStock());
    }
}
