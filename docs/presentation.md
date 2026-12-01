# План презентации (для разработчиков)

1. **Задача и стек** — Kotlin, Jetpack Compose, Android 13+, Pocketbase (REST).
2. **Структура репозитория** — три проекта: `uikit`, `network`, `app` (composite build), `backend`.
3. **Схема классов** — см. диаграмму в [`architecture.md`](architecture.md): presentation → domain ← data → MatuleRemoteDataSource → MatuleApi → HttpClient.
4. **Архитектурные решения** — слои DOMAIN / DATA / PRESENTATION, абстракции над сетью (заменяемая библиотека),
   общий `MessageBus` для ошибок, `BaseViewModel`/`ProductsViewModel` (DRY).
5. **UIKit** — тема, иконочный шрифт из SVG, компоненты и демо-проект со всеми состояниями.
6. **Хранение** — DataStore: сессия, PIN-хэш, кэш главной, последний экран, черновик профиля; PDF через PdfRenderer.
7. **Аппаратные возможности** — камера/галерея, биометрия, локальные уведомления через WorkManager.
8. **Библиотеки** — OkHttp, kotlinx.serialization, Navigation Compose, DataStore, WorkManager, Biometric, Coil, AppMetrica.
   Не использовали Retrofit (OkHttp + сериализация покрывают всё и легче заменить), Hilt (ручной DI проще).
9. **Метрика** — события `project_field_type`, `project_field_title`, `project_field_date_start`, `project_field_date_end`,
   `project_field_recipient`, `project_field_source`, `project_field_category`, `project_field_image_camera|gallery`,
   `project_submit`, `project_created`. Сюда — скриншот диаграммы активности из AppMetrica.
