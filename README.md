# Wardrop — Online Clothing Store

Итоговый проект по Java: интернет-магазин одежды с базой данных MySQL, графическим интерфейсом Swing и чистой архитектурой.
Проект — развитие нашего первого проекта **«OOP Online Clothing Store»** (консольное приложение): все его классы и логика сохранены, но теперь данные хранятся в базе, а работа идёт через окна.

**Команда (группа 24.250):** Багдаулетов Ибрахим, Садыков Шахмурат

---

## Возможности

**Покупатель**
- регистрация и вход (пароль хранится как SHA-256 с солью);
- каталог: поиск, фильтр по типу и размеру, 4 вида сортировки, «только в наличии», карточка товара, недавно просмотренные;
- корзина: добавить, изменить количество, удалить, очистить; скидка 5 %;
- оформление заказа (адрес и телефон), оплата картой или наличными, отмена заказа (товары возвращаются на склад);
- предзаказ (форма с компонентами Swing).

**Администратор**
- CRUD товаров (футболки, джинсы, куртки, худи), пополнение склада;
- все заказы: состав, отмена;
- пользователи: просмотр и удаление;
- склад: фоновый поток «Монитор остатков» (запуск, остановка, `isAlive()`, порог и интервал).

Данные сохраняются в MySQL и остаются после перезапуска программы.

## Архитектура

```
src/main/java/kz/wardrop
├── domain                  ← ядро, ни от чего не зависит
│   ├── entity              User, Admin, Customer, Product, TShirt, Jeans, Jacket, Hoodie,
│   │                       Cart, CartItem, Order, Payment, OrderStatus, PaymentMethod …
│   ├── repository          ProductRepository, UserRepository, OrderRepository (интерфейсы)
│   └── exception           StoreException, OutOfStockException, DataAccessException
├── application             ← бизнес-логика
│   ├── service             StoreService, AuthService, OrderService, StatsService
│   ├── sort                SortStrategy + SortByName / SortByPrice / SortByPriceDesc / SortByStock
│   ├── builder             ProductBuilder
│   ├── event               EventBus, StoreObserver, StoreEvent
│   ├── task                DataLoaderTask, LowStockMonitor (потоки)
│   ├── security            PasswordEncoder (интерфейс)
│   └── dto                 StatsDto, LowStockReport
├── infrastructure          ← JDBC и MySQL
│   ├── datasource          DatabaseConfig (Singleton, читает db.properties), SqlErrorHandler
│   ├── repository          ProductRepositoryImpl, UserRepositoryImpl, OrderRepositoryImpl
│   └── security            Sha256PasswordEncoder
├── presentation            ← окна и контроллеры
│   ├── controller          Controller<T>, ProductController, OrderAdminController, UserController,
│   │                       AuthController, ShopController, CustomerOrderController
│   └── ui                  LoginFrame, Dashboard, CatalogPage, CartPage, MyOrdersPage, StockPage …
├── AppContext.java         ← здесь всё собирается вместе
└── Main.java
```

Зависимости направлены внутрь: `presentation → application → domain ← infrastructure`.
Сервисы работают с **интерфейсами** репозиториев, а конкретные JDBC-классы подставляются только в `AppContext` (принцип инверсии зависимостей). Обработчики кнопок ничего не считают сами — они вызывают контроллер, а контроллер — сервис.

## Требования задания → где в коде

| Требование | Где реализовано |
|---|---|
| **List** | `StoreService.products`, `Customer.orders`, `Order.items`, `Cart.items` |
| **Map** | `StoreService.productsById` (поиск товара по id), `OrderRepositoryImpl` (позиции по заказам), `OrderAdminController.byId` |
| **Set** | `StoreService.getSizes()` / `getCategories()` (уникальные размеры и типы для фильтров), `LowStockMonitor.alreadyReported` |
| for / for-each / Iterator | `StatsService.load()`, `StoreService.search()`, `Cart.removeItem()` через `Iterator` |
| **Поток** | `DataLoaderTask` — загрузка данных после входа; `LowStockMonitor` — проверка склада каждые N секунд (`start`, `interrupt`, `isAlive`) |
| **Strategy** | сортировка каталога: `SortStrategy` и 4 реализации |
| **Builder** | `ProductBuilder` создаёт нужный подкласс товара (форма товара и чтение из БД) |
| **Observer** | `EventBus` + `StoreObserver` (окно обновляется по событиям), `CartListener` (счётчик корзины) |
| **Singleton** | `DatabaseConfig.getInstance()` |
| Интерфейсы и абстракции | `User`, `Product`, `Controller<T>` (абстрактные), `*Repository`, `SortStrategy`, `PasswordEncoder` |
| SOLID | S — каждый класс отвечает за одно; O — новый тип `Hoodie` и сортировка `SortByStock` добавлены без изменения старого кода; L — `Admin`/`Customer` вместо `User`; I — маленькие интерфейсы; D — сервисы зависят от интерфейсов репозиториев |
| База данных + CRUD | `sql/wardrop_store.sql`, `*RepositoryImpl` (SELECT / INSERT / UPDATE / DELETE, транзакции) |
| GUI | Swing + FlatLaf, пакет `presentation.ui` |

## Связь с первым проектом

| Первый проект (консоль) | Этот проект |
|---|---|
| `User`, `Admin`, `Customer` | те же классы в `domain.entity` (+ хэш пароля, скидка 5 % у `Customer`) |
| `Product`, `TShirt`, `Jeans`, `Jacket` | те же классы + новый `Hoodie` |
| `Cart`, `CartItem` | те же + уведомления `CartListener` |
| `Order`, `Payment`, `OrderStatus` | те же, теперь сохраняются в таблицы `orders`, `order_items`, `payments` |
| `Store` (список товаров в памяти) | `StoreService` + `ProductRepository` (MySQL) |
| меню в консоли | окна `LoginFrame` и `Dashboard` |
| `OutOfStockException` | осталась, плюс `DataAccessException` для ошибок базы |

## Как запустить

1. Установить **JDK 17+**, **MySQL 8** и **IntelliJ IDEA**.
2. Создать базу: открыть `sql/wardrop_store.sql` в MySQL Workbench и выполнить (⚡), или в консоли:
   ```
   mysql -u root -p < sql/wardrop_store.sql
   ```
   Скрипт создаёт базу с нуля и сразу заполняет её: 18 пользователей, 79 товаров, 50 заказов, 37 платежей. Данные вымышленные. **Внимание:** повторный запуск удаляет старую базу `wardrop_store`.
   Если база уже есть и её нужно только дополнить, выполните `sql/demo_data.sql`.
3. Скопировать `src/main/resources/db.properties.example` → `src/main/resources/db.properties` и вписать **свой** пароль от MySQL.
4. Открыть папку проекта в IntelliJ IDEA → Maven загрузит библиотеки (MySQL Connector/J, FlatLaf).
5. Запустить `kz.wardrop.Main`.

**Демо-аккаунты**

| Логин | Пароль | Роль |
|---|---|---|
| `admin` | `admin123` | Администратор |
| `aigerim` | `aigerim123` | Покупатель |
| `daniyar` | `daniyar123` | Покупатель |
| `aruzhan` (и другие демо-покупатели) | `demo1234` | Покупатель с историей заказов |

Это учебные пароли для проверки; в базе они хранятся только в виде хэша.

## Тесты

31 автоматический тест на JUnit 5 лежит в `src/test/java`. Базу данных они не требуют: репозитории подменяются классами `InMemory*Repository`, и это возможно, потому что сервисы зависят от интерфейсов (принцип D из SOLID).

Проверяется: корзина и исключения, заказ и оплата, наследование и полиморфизм товаров, паттерны Builder, Strategy и Observer, коллекции List/Map/Set, регистрация и вход, оформление, оплата и отмена заказа, работа потока «Монитор остатков».

Запуск в IntelliJ: правый клик по папке `src/test/java` → **Run 'All Tests'**, или в терминале `mvn test`.

## Безопасность

- `db.properties` с настоящим паролем MySQL **не загружается в GitHub** — он указан в `.gitignore`. В репозитории лежит только шаблон `db.properties.example`.
- Пароли пользователей хранятся как SHA-256 с солью, не открытым текстом.
- Номер карты не сохраняется — только последние 4 цифры.
- Все запросы — через `PreparedStatement` (защита от SQL-инъекций).

## Кто что сделал

| Багдаулетов Ибрахим | Садыков Шахмурат |
|---|---|
| структура проекта, `pom.xml`, `.gitignore` | паттерн Strategy (сортировки) |
| SQL-скрипт базы данных | паттерн Builder (`ProductBuilder`) |
| `domain`: сущности из первого проекта, интерфейсы репозиториев | паттерн Observer (`EventBus`, `CartListener`) |
| `infrastructure`: `DatabaseConfig`, JDBC-репозитории, хэширование | `StoreService`, `StatsService` (коллекции) |
| `AuthService`, `OrderService` | контроллеры `presentation.controller` |
| потоки `DataLoaderTask`, `LowStockMonitor` | окна покупателя: каталог, корзина, мои заказы |
| окна администратора, вход и регистрация | README, тестирование |

Каждый участник разбирается во всём проекте и может объяснить любую его часть.
