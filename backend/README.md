# Backend: Pocketbase

Серверная часть Matule — [Pocketbase](https://pocketbase.io) v0.23+, доступ только через REST API.

## Запуск

```bash
# скачать pocketbase под свою ОС с GitHub Releases и положить рядом
./pocketbase serve --http=0.0.0.0:8090 --migrationsDir=./pb_migrations
```

При первом запуске Pocketbase применит миграции:

- `1764500000_matule_schema.js` — коллекции `news`, `products`, `cart`, `orders`, `projects` и поля профиля в `users`;
- `1764500001_matule_seed.js` — тестовые акции и каталог.

Картинки акций можно загрузить в админке `http://127.0.0.1:8090/_/`.

Эмулятор Android видит хост по адресу `http://10.0.2.2:8090`. Адрес задаётся в `app/app/build.gradle.kts` (`BASE_URL`).

## Спецификация

`openapi.yaml` — все запросы, которые использует приложение (авторизация, профиль, акции, каталог, поиск,
корзина, заказы, проекты).
