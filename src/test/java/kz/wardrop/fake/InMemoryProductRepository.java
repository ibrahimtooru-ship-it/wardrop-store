package kz.wardrop.fake;

import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.repository.ProductRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Хранилище товаров в памяти для тестов.
 * Сервисы зависят от интерфейса ProductRepository (принцип D из SOLID),
 * поэтому в тестах базу MySQL можно заменить этим классом.
 */
public class InMemoryProductRepository implements ProductRepository {
    private final Map<Integer, Product> data = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public List<Product> findAll() {
        return new ArrayList<>(data.values());
    }

    @Override
    public Product findById(int id) {
        return data.get(id);
    }

    @Override
    public int add(Product product) {
        product.setId(nextId++);
        data.put(product.getId(), product);
        return product.getId();
    }

    @Override
    public boolean update(Product product) {
        if (!data.containsKey(product.getId())) {
            return false;
        }
        data.put(product.getId(), product);
        return true;
    }

    @Override
    public boolean delete(int id) {
        return data.remove(id) != null;
    }

    @Override
    public boolean increaseStock(int id, int quantity) {
        Product product = data.get(id);
        if (product == null) {
            return false;
        }
        product.increaseStock(quantity);
        return true;
    }

    @Override
    public List<Product> findLowStock(int threshold) {
        List<Product> result = new ArrayList<>();
        for (Product product : data.values()) {
            if (product.getStock() <= threshold) {
                result.add(product);
            }
        }
        return result;
    }
}
