package kz.wardrop.presentation.controller;

import kz.wardrop.domain.exception.DataAccessException;
import kz.wardrop.domain.exception.StoreException;

import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * Базовый контроллер таблицы (из работы по Java Swing): load / add / edit / delete.
 * Контроллер получает команды от кнопок Dashboard и вызывает СЕРВИСЫ (application),
 * а не базу данных напрямую.
 */
public abstract class Controller<T> {

    @FunctionalInterface
    protected interface Action {
        void run() throws StoreException;
    }

    protected final DefaultTableModel model;
    protected JTable table;
    private Runnable onDataChanged = () -> {
    };

    protected Controller() {
        Class<?>[] types = getColumnTypes();
        this.model = new DefaultTableModel(getColumns(), 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return types[column];
            }
        };
    }

    public void attach(JTable table, Runnable onDataChanged) {
        this.table = table;
        this.onDataChanged = onDataChanged;
    }

    public DefaultTableModel getModel() {
        return model;
    }

    // ===================== CRUD =====================

    /** load() — загрузка списка и обновление таблицы. */
    public boolean load() {
        try {
            loadOrThrow();
            return true;
        } catch (StoreException e) {
            showError(e);
            return false;
        }
    }

    public void loadOrThrow() throws StoreException {
        List<T> items = fetchAll();
        model.setRowCount(0);
        for (T item : items) {
            model.addRow(toRow(item));
        }
    }

    /** add() — добавление через форму. */
    public void add() {
        run(() -> {
            T item = showAddForm();
            if (item != null) {
                create(item);
                dataChanged();
                showInfo("Запись «" + item + "» добавлена.");
            }
        });
    }

    /** edit() — изменение выбранной записи. */
    public void edit() {
        Integer id = selectedId();
        if (id == null) {
            return;
        }
        run(() -> {
            T updated = showEditForm(findById(id));
            if (updated != null) {
                update(updated);
                dataChanged();
            }
        });
    }

    /** delete() — удаление выбранной записи после подтверждения. */
    public void delete() {
        Integer id = selectedId();
        if (id == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(table,
                "Удалить запись «" + selectedTitle() + "» (ID " + id + ")?\nЭто действие нельзя отменить.",
                "Подтверждение удаления", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer == JOptionPane.YES_OPTION) {
            run(() -> {
                remove(id);
                dataChanged();
            });
        }
    }

    // ===================== Вспомогательное =====================

    public boolean canAdd() {
        return true;
    }

    public boolean canEdit() {
        return true;
    }

    public boolean canDelete() {
        return true;
    }

    protected void dataChanged() {
        load();
        onDataChanged.run();
    }

    protected Integer selectedId() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(table, "Сначала выберите строку в таблице.",
                    "Нет выбранной записи", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return (Integer) model.getValueAt(table.convertRowIndexToModel(viewRow), 0);
    }

    protected String selectedTitle() {
        return String.valueOf(model.getValueAt(table.convertRowIndexToModel(table.getSelectedRow()), getTitleColumn()));
    }

    protected int getTitleColumn() {
        return 1;
    }

    protected void run(Action action) {
        try {
            action.run();
        } catch (StoreException e) {
            showError(e);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(table, e.getMessage(), "Проверьте данные", JOptionPane.WARNING_MESSAGE);
        }
    }

    protected void showError(StoreException e) {
        boolean dbError = e instanceof DataAccessException;
        JOptionPane.showMessageDialog(table, e.getMessage(), dbError ? "Ошибка базы данных" : "Ошибка",
                dbError ? JOptionPane.ERROR_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    protected void showInfo(String message) {
        JOptionPane.showMessageDialog(table, message, "Готово", JOptionPane.INFORMATION_MESSAGE);
    }

    // ===== Что задаёт конкретный контроллер =====

    protected abstract String[] getColumns();

    protected abstract Class<?>[] getColumnTypes();

    protected abstract Object[] toRow(T item);

    protected abstract List<T> fetchAll() throws StoreException;

    protected abstract T findById(int id) throws StoreException;

    protected T showAddForm() throws StoreException {
        return null;
    }

    protected T showEditForm(T current) throws StoreException {
        return null;
    }

    protected void create(T item) throws StoreException {
    }

    protected void update(T item) throws StoreException {
    }

    protected void remove(int id) throws StoreException {
    }
}
