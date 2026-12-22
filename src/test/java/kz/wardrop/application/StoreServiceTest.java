package kz.wardrop.application;

import kz.wardrop.application.event.EventBus;
import kz.wardrop.application.event.StoreEventType;
import kz.wardrop.application.service.StoreService;
import kz.wardrop.application.sort.SortByPrice;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.entity.ProductType;
import kz.wardrop.domain.entity.TShirt;
import kz.wardrop.domain.exception.StoreException;
import kz.wardrop.fake.InMemoryProductRepository;
import kz.wardrop.fake.TestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("StoreService: коллекции List, Map, Set и CRUD")
class StoreServiceTest {
    private StoreService store;
    private InMemoryProductRepository repository;
    private final List<StoreEventType> events = new ArrayList<>();

    @BeforeEach
    void setUp() throws StoreException {
        repository = new InMemoryProductRepository();
        TestData.fill(repository);
        EventBus bus = new EventBus();
        bus.subscribe(e -> events.add(e.getType()));
        store = new StoreService("Wardrop", repository, bus);
        store.reload();
    }

    @Test
    @DisplayName("Map: поиск товара по ID, неизвестный ID — исключение")
    void findById() throws StoreException {
        assertEquals("Ветровка Wardrop", store.findProductById(6).getName());
        assertThrows(StoreException.class, () -> store.findProductById(100));
    }

    @Test
    @DisplayName("Set: размеры и категории без повторов, по порядку")
    void uniqueSizesAndCategories() {
        assertEquals(List.of("M", "L", "XL", "32"), store.getSizes());
        assertEquals(4, store.getCategories().size());
    }

    @Test
    @DisplayName("поиск с фильтрами и сортировкой")
    void search() {
        store.setSortStrategy(new SortByPrice());
        List<Product> hoodies = store.search("", ProductType.HOODIE, null, true);
        assertEquals(2, hoodies.size());
        assertEquals("Свитшот Basic Grey", hoodies.get(0).getName());
        assertEquals(1, store.search("graffiti", null, null, false).size());
        assertEquals(3, store.search("", null, "M", false).size());
    }

    @Test
    @DisplayName("LinkedList: недавно просмотренные — не больше 5, без повторов")
    void recentlyViewed() throws StoreException {
        for (int id = 1; id <= 7; id++) {
            store.viewProduct(store.findProductById(id));
        }
        store.viewProduct(store.findProductById(5));
        List<Product> recent = store.getRecentlyViewed();
        assertEquals(5, recent.size());
        assertEquals(5, recent.get(0).getId());
    }

    @Test
    @DisplayName("CRUD: добавить, изменить, пополнить, удалить + события Observer")
    void crud() throws StoreException {
        int id = store.addProduct(new TShirt(0, "Футболка Test", 5000, 3, "S", false));
        assertEquals(9, store.getProducts().size());
        Product product = store.findProductById(id);
        product.setPrice(6000);
        store.updateProduct(product);
        store.restock(id, 7);
        assertEquals(10, store.findProductById(id).getStock());
        store.deleteProduct(id);
        assertEquals(8, store.getProducts().size());
        assertTrue(events.contains(StoreEventType.PRODUCTS_CHANGED));
    }

    @Test
    @DisplayName("пополнение на 0 или меньше — исключение")
    void wrongRestock() {
        assertThrows(StoreException.class, () -> store.restock(1, 0));
    }
}
