package kz.wardrop.application.event;

/** Событие магазина: тип и необязательные данные. */
public class StoreEvent {
    private final StoreEventType type;
    private final Object data;

    public StoreEvent(StoreEventType type) {
        this(type, null);
    }

    public StoreEvent(StoreEventType type, Object data) {
        this.type = type;
        this.data = data;
    }

    public StoreEventType getType() {
        return type;
    }

    public Object getData() {
        return data;
    }
}
