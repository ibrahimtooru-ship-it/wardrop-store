package kz.wardrop.domain.exception;

/** Ошибка при работе с хранилищем данных. Скрывает SQLException от верхних слоёв. */
public class DataAccessException extends StoreException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
