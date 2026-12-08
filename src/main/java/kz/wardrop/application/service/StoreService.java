package kz.wardrop.application.service;

import kz.wardrop.application.event.EventBus;
import kz.wardrop.application.event.StoreEventType;
import kz.wardrop.application.sort.SortByName;
import kz.wardrop.application.sort.SortStrategy;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.entity.ProductType;
import kz.wardrop.domain.exception.DataAccessException;
import kz.wardrop.domain.exception.StoreException;
import kz.wardrop.domain.repository.ProductRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Каталог магазина. Развитие класса Store из первого проекта:
 * товары теперь хранятся в базе, а в памяти — в коллекциях для быстрой работы.
 */
public class StoreService {
    private static final List<String> SIZE_ORDER = Arrays.asList("XS", "S", "M", "L", "XL", "XXL");
    private static final int RECENT_LIMIT = 5;

    private final String name;
    private final ProductRepository repository;
    private final EventBus events;

    // List — каталог по порядку (показ, сортировка, фильтрация)
    private final List<Product> products = new ArrayList<>();
    // Map — быстрый поиск товара по ID без перебора всего списка
    private final Map<Integer, Product> productsById = new HashMap<>();
    // Set — уникальные размеры и категории для фильтров (без повторов)
    private final Set<String> sizes = new HashSet<>();
    private final Set<ProductType> categories = new HashSet<>();
    // LinkedList — недавно просмотренные: добавляем в начало, лишнее убираем с конца
    private final LinkedList<Product> recentlyViewed = new LinkedList<>();

    // Strategy: способ сортировки можно менять во время работы
    private SortStrategy sortStrategy = new SortByName();

    public StoreService(String name, ProductRepository repository, EventBus events) {
        this.name = name;
        this.repository = repository;
        this.events = events;
    }

    public String getName() {
        return name;
    }

    /** Загружает каталог из базы и заполняет коллекции. */
    public synchronized void reload() throws DataAccessException {
        List<Product> loaded = repository.findAll();
        products.clear();
        productsById.clear();
        sizes.clear();
        categories.clear();
        for (Product product : loaded) {
            products.add(product);
            productsById.put(product.getId(), product);
            sizes.add(product.getSize());
            categories.add(product.getType());
        }
        // Недавно просмотренные заменяем на свежие объекты, удалённые убираем
        List<Product> fresh = new ArrayList<>();
        for (Product viewed : recentlyViewed) {
            Product current = productsById.get(viewed.getId());
            if (current != null) {
                fresh.add(current);
            }
        }
        recentlyViewed.clear();
        recentlyViewed.addAll(fresh);
    }

    public synchronized List<Product> getProducts() {
        return new ArrayList<>(products);
    }

    /** Товары в наличии (метод из первого проекта). */
    public synchronized List<Product> getAvailableProducts() {
        List<Product> available = new ArrayList<>();
        for (Product product : products) {
            if (product.getStock() > 0) {
                available.add(product);
            }
        }
        return available;
    }

    /** Поиск по ID через Map (в первом проекте был перебор списка). */
    public synchronized Product findProductById(int id) throws StoreException {
        Product product = productsById.get(id);
        if (product == null) {
            throw new StoreException("Товар с ID " + id + " не найден.");
        }
        return product;
    }

    /** Поиск и фильтрация каталога + сортировка выбранной стратегией. */
    public synchronized List<Product> search(String text, ProductType type, String size, boolean onlyAvailable) {
        String query = text == null ? "" : text.trim().toLowerCase();
        List<Product> result = new ArrayList<>();
        for (Product product : products) {
            if (!query.isEmpty() && !product.getName().toLowerCase().contains(query)) {
                continue;
            }
            if (type != null && product.getType() != type) {
                continue;
            }
            if (size != null && !product.getSize().equals(size)) {
                continue;
            }
            if (onlyAvailable && product.getStock() == 0) {
                continue;
            }
            result.add(product);
        }
        sortStrategy.sort(result);
        return result;
    }

    public synchronized void setSortStrategy(SortStrategy sortStrategy) {
        if (sortStrategy == null) {
            throw new IllegalArgumentException("Стратегия сортировки не может быть null.");
        }
        this.sortStrategy = sortStrategy;
    }

    public synchronized SortStrategy getSortStrategy() {
        return sortStrategy;
    }

    /** Уникальные размеры из Set, упорядоченные: XS … XXL, затем числовые. */
    public synchronized List<String> getSizes() {
        List<String> result = new ArrayList<>(sizes);
        result.sort((a, b) -> {
            int ia = SIZE_ORDER.indexOf(a);
            int ib = SIZE_ORDER.indexOf(b);
            if (ia >= 0 && ib >= 0) return Integer.compare(ia, ib);
            if (ia >= 0) return -1;
            if (ib >= 0) return 1;
            return a.compareTo(b);
        });
        return result;
    }

    public synchronized List<ProductType> getCategories() {
        List<ProductType> result = new ArrayList<>(categories);
        result.sort((a, b) -> Integer.compare(a.ordinal(), b.ordinal()));
        return result;
    }

    /** Покупатель открыл товар — запоминаем в истории просмотров. */
    public synchronized void viewProduct(Product product) {
        recentlyViewed.remove(product);
        recentlyViewed.addFirst(product);
        if (recentlyViewed.size() > RECENT_LIMIT) {
            recentlyViewed.removeLast();
        }
    }

    public synchronized List<Product> getRecentlyViewed() {
        return new ArrayList<>(recentlyViewed);
    }

    // ===== Операции администратора (addProduct и restock — из первого проекта) =====

    public int addProduct(Product product) throws StoreException {
        int id = repository.add(product);
        reload();
        events.publish(StoreEventType.PRODUCTS_CHANGED);
        return id;
    }

    public void updateProduct(Product product) throws StoreException {
        if (!repository.update(product)) {
            throw new StoreException("Товар не найден. Обновите список.");
        }
        reload();
        events.publish(StoreEventType.PRODUCTS_CHANGED);
    }

    public void deleteProduct(int id) throws StoreException {
        if (!repository.delete(id)) {
            throw new StoreException("Товар не найден. Обновите список.");
        }
        reload();
        events.publish(StoreEventType.PRODUCTS_CHANGED);
    }

    public void restock(int id, int quantity) throws StoreException {
        if (quantity <= 0) {
            throw new StoreException("Количество должно быть больше 0.");
        }
        findProductById(id);
        repository.increaseStock(id, quantity);
        reload();
        events.publish(StoreEventType.PRODUCTS_CHANGED);
    }

    /** Свежие данные прямо из базы — для фонового монитора остатков. */
    public List<Product> findLowStock(int threshold) throws DataAccessException {
        return repository.findLowStock(threshold);
    }
}
