package kz.wardrop.infrastructure.datasource;

import kz.wardrop.domain.exception.DataAccessException;

import java.sql.SQLException;

/** Переводит SQLException в понятное сообщение и DataAccessException. */
public final class SqlErrorHandler {

    private SqlErrorHandler() {
    }

    public static DataAccessException wrap(SQLException e) {
        return new DataAccessException(message(e), e);
    }

    public static String message(SQLException e) {
        if ("CONFIG".equals(e.getSQLState())) {
            return e.getMessage();
        }
        switch (e.getErrorCode()) {
            case 1062:
                return "Такая запись уже существует (повтор уникального значения).";
            case 1451:
                return "Нельзя удалить запись: на неё ссылаются другие данные (например, заказы).";
            case 1452:
                return "Связанная запись не найдена.";
            case 3819:
            case 4025:
                return "Значение не прошло проверку в базе (цена, количество или статус).";
            case 1045:
                return "Неверный логин или пароль MySQL. Проверьте файл db.properties.";
            case 1049:
                return "База wardrop_store не найдена. Выполните скрипт sql/wardrop_store.sql.";
            case 1146:
                return "Таблицы не найдены. Выполните скрипт sql/wardrop_store.sql.";
            case 0:
                return "Нет подключения к MySQL: сервер не запущен или недоступен.";
            default:
                return "Ошибка базы данных (" + e.getErrorCode() + "): " + e.getMessage();
        }
    }
}
