package kz.wardrop.presentation.controller;

import kz.wardrop.application.service.StatsService;
import kz.wardrop.application.service.StoreService;
import kz.wardrop.domain.entity.Product;
import kz.wardrop.domain.exception.StoreException;
import kz.wardrop.presentation.ui.ProductForm;

import javax.swing.JOptionPane;
import java.util.List;

/** Админ: CRUD товаров и пополнение склада (restock из первого проекта). */
public class ProductController extends Controller<Product> {
    private final StoreService store;

    public ProductController(StoreService store) {
        this.store = store;
    }

    @Override
    protected String[] getColumns() {
        return new String[]{"ID", "Название", "Тип", "Размер", "Особенность", "Цена", "Остаток"};
    }

    @Override
    protected Class<?>[] getColumnTypes() {
        return new Class<?>[]{Integer.class, String.class, String.class, String.class, String.class, Double.class, Integer.class};
    }

    @Override
    protected Object[] toRow(Product p) {
        return new Object[]{p.getId(), p.getName(), p.getCategory(), p.getSize(), p.getFeature(), p.getPrice(), p.getStock()};
    }

    @Override
    protected List<Product> fetchAll() {
        return store.getProducts();
    }

    /** Refresh: перечитать каталог из базы. */
    public void refresh() {
        run(() -> {
            store.reload();
            loadOrThrow();
        });
    }

    @Override
    protected Product findById(int id) throws StoreException {
        return store.findProductById(id);
    }

    @Override
    protected Product showAddForm() {
        return new ProductForm(null).show(table, "Новый товар");
    }

    @Override
    protected Product showEditForm(Product current) {
        return new ProductForm(current).show(table, "Изменение товара (ID " + current.getId() + ")");
    }

    @Override
    protected void create(Product product) throws StoreException {
        store.addProduct(product);
    }

    @Override
    protected void update(Product product) throws StoreException {
        store.updateProduct(product);
    }

    @Override
    protected void remove(int id) throws StoreException {
        store.deleteProduct(id);
    }

    /** Пополнение склада выбранного товара. */
    public void restock() {
        Integer id = selectedId();
        if (id != null) {
            restock(id);
        }
    }

    public void restock(int id) {
        run(() -> {
            Product product = store.findProductById(id);
            Object input = JOptionPane.showInputDialog(table,
                    "Сколько единиц добавить к товару «" + product.getName() + "»?\nСейчас на складе: "
                            + product.getStock() + " шт.", "Пополнение склада",
                    JOptionPane.PLAIN_MESSAGE, null, null, String.valueOf(StatsService.LOW_STOCK_THRESHOLD * 2));
            if (input == null) {
                return;
            }
            int quantity;
            try {
                quantity = Integer.parseInt(input.toString().trim());
            } catch (NumberFormatException e) {
                throw new StoreException("Введите целое число.");
            }
            store.restock(id, quantity);
            dataChanged();
        });
    }
}
