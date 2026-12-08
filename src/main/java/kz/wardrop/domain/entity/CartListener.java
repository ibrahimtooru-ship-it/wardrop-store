package kz.wardrop.domain.entity;

/** Наблюдатель корзины (паттерн Observer): узнаёт о каждом изменении корзины. */
public interface CartListener {
    void onCartChanged(Cart cart);
}
