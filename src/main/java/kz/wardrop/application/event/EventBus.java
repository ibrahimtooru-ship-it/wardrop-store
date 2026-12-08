package kz.wardrop.application.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Субъект паттерна Observer. Сервисы публикуют события (товары изменились,
 * оформлен заказ, мало товара на складе), а интерфейс подписывается и обновляется.
 * Сервисы при этом ничего не знают об окнах — связанность низкая.
 */
public class EventBus {
    // Потокобезопасный список: события приходят и из фоновых потоков
    private final List<StoreObserver> observers = new CopyOnWriteArrayList<>();

    public void subscribe(StoreObserver observer) {
        observers.add(observer);
    }

    public void unsubscribe(StoreObserver observer) {
        observers.remove(observer);
    }

    public void publish(StoreEvent event) {
        for (StoreObserver observer : observers) {
            observer.onStoreEvent(event);
        }
    }

    public void publish(StoreEventType type) {
        publish(new StoreEvent(type));
    }
}
