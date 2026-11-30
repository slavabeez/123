# Архитектура

```mermaid
flowchart LR
  subgraph app[Проект app]
    P[presentation<br/>экраны + ViewModel] --> D[domain<br/>модели, интерфейсы репозиториев, use case]
    DATA[data<br/>репозитории, DataStore, WorkManager, AppMetrica] --> D
    DATA --> RDS[MatuleRemoteDataSource<br/>абстракция сети]
  end
  RDS -.реализация.-> NET[(network<br/>MatuleApi / PocketBaseMatuleApi)]
  NET --> HTTP[HttpClient<br/>OkHttpTransport]
  P --> UI[(uikit<br/>компоненты, тема, иконочный шрифт)]
  HTTP --> PB[(Pocketbase REST API)]
```

## Пакеты приложения

```
ru.matule.app
├── domain        — модели, Outcome, интерфейсы репозиториев и сервисов, use case (валидация, регистрация)
├── data
│   ├── remote    — MatuleRemoteDataSource (абстракция) и NetworkRemoteDataSource (реализация на ru.matule:network)
│   ├── local     — AppPreferences (DataStore), PersistentTokenStorage, сериализация кэша и черновиков
│   ├── repository— реализации репозиториев
│   └── system    — уведомления (WorkManager), Яндекс AppMetrica
├── presentation  — экраны по фичам (auth, pin, home, catalog, cart, projects, profile, documents),
│                   navigation, common (BaseViewModel, MessageBus, форматирование)
├── AppContainer  — ручной DI
├── MatuleApp     — Application
└── MainActivity  — единственная Activity
```

Экран зависит только от своей ViewModel; ViewModel — только от интерфейсов domain. Изменение одного экрана
не затрагивает другие (кроме переходов в `MatuleNavHost`).

## Принятые решения

- **Composite build** вместо модулей одного проекта: UIKit и сеть — действительно отдельные проекты
  (`uikit/`, `network/`), приложение подключает их по координатам `ru.matule:uikit` / `ru.matule:network`.
- **Сетевая библиотека на чистом Kotlin/JVM** — тестируется без эмулятора (MockWebServer).
- **Ручной DI** (`AppContainer`) вместо Hilt/Koin — меньше зависимостей на площадке.
- **DataStore** для сессии, PIN (хэш SHA-256), кэша, черновиков, последнего экрана.
- **WorkManager** для отложенных локальных уведомлений: переживает закрытие приложения.
