package kz.wardrop.presentation.controller;

import kz.wardrop.application.service.AuthService;
import kz.wardrop.domain.entity.Customer;
import kz.wardrop.domain.entity.User;
import kz.wardrop.domain.exception.StoreException;

/** Вход и регистрация (Register / Login из меню первого проекта). */
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    public User login(String username, char[] password) throws StoreException {
        return auth.login(username, new String(password));
    }

    public Customer register(String username, String fullName, char[] password, char[] repeat) throws StoreException {
        String pass = new String(password);
        if (!pass.equals(new String(repeat))) {
            throw new StoreException("Пароли не совпадают.");
        }
        return auth.register(username, pass, fullName);
    }
}
