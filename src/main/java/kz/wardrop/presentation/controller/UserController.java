package kz.wardrop.presentation.controller;

import kz.wardrop.application.service.AuthService;
import kz.wardrop.domain.entity.User;
import kz.wardrop.domain.exception.StoreException;

import java.util.List;

/** Админ: список пользователей и удаление. */
public class UserController extends Controller<User> {
    private final AuthService auth;
    private final User currentUser;

    public UserController(AuthService auth, User currentUser) {
        this.auth = auth;
        this.currentUser = currentUser;
    }

    @Override
    protected String[] getColumns() {
        return new String[]{"ID", "Логин", "Имя", "Роль", "Скидка"};
    }

    @Override
    protected Class<?>[] getColumnTypes() {
        return new Class<?>[]{Integer.class, String.class, String.class, String.class, String.class};
    }

    @Override
    protected Object[] toRow(User u) {
        return new Object[]{u.getId(), u.getUsername(), u.getFullName(), u.getRoleTitle(),
                Math.round(u.getDiscountRate() * 100) + "%"};
    }

    @Override
    protected List<User> fetchAll() throws StoreException {
        return auth.getAllUsers();
    }

    @Override
    protected User findById(int id) throws StoreException {
        for (User user : auth.getAllUsers()) {
            if (user.getId() == id) {
                return user;
            }
        }
        throw new StoreException("Пользователь не найден.");
    }

    @Override
    public boolean canAdd() {
        return false;
    }

    @Override
    public boolean canEdit() {
        return false;
    }

    @Override
    protected void remove(int id) throws StoreException {
        auth.deleteUser(id, currentUser);
    }
}
