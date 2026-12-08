package kz.wardrop.application.event;

/** Наблюдатель (паттерн Observer). Реализуется окнами и панелями интерфейса. */
public interface StoreObserver {
    void onStoreEvent(StoreEvent event);
}
