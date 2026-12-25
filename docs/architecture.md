# Архитектура проекта VkEducation

Проект построен по принципам **Clean Architecture** с использованием **MVVM** на слое представления и **Hilt** для внедрения зависимостей.

## Структура пакетов
- **`presentation`** — экраны на Jetpack Compose, UI-компоненты, `ViewModel`, модели состояния экрана (`UiState`) и навигация (`NavHost`). Не содержит логики работы с сетью или БД.
- **`domain`** — бизнес-модели (`AppModel`, `AppDetails`), интерфейсы репозиториев (`AppsRepository`) и сценарии использования (`UseCase`). Не зависит от Android SDK и фреймворков.
- **`data`** — реализации репозиториев (`AppsRepositoryImpl`), сетевые модели (`DTO`), мапперы (`AppsMapper`), источники данных (Retrofit API, Room DAO).
- **`di`** — Hilt-модули (`NetworkModule`, `RepositoryModule`, `DatabaseModule`), связывающие интерфейсы `domain` с их реализациями в `data`.

## Поток данных в карточке приложения
1. **Запрос данных:** При открытии экрана карточки (например, `AppDetailsScreen`) `AppDetailsViewModel` получает `appId` из аргументов навигации (`SavedStateHandle` или параметра).
2. **Получение модели:** `ViewModel` вызывает `UseCase` или напрямую метод интерфейса репозитория, например `appsRepository.getAppDetails(appId)` (см. [AppDetailsViewModel.kt](app/src/main/java/com/example/vkeducation/presentation/details/AppDetailsViewModel.kt)).
3. **Маппинг:** В `AppsRepositoryImpl` (см. [AppsRepositoryImpl.kt](app/src/main/java/com/example/vkeducation/data/repository/AppsRepositoryImpl.kt)) данные запрашиваются через Retrofit API в виде `AppDetailsDto`, после чего преобразуются в доменную модель с помощью маппера (см. [AppsMapper.kt](app/src/main/java/com/example/vkeducation/data/mapper/AppsMapper.kt)).
4. **Обновление Compose UI:** `AppDetailsViewModel` хранит состояние в `MutableStateFlow<AppDetailsUiState>` и отдаёт наружу публичный `val uiState: StateFlow<AppDetailsUiState>`. В Composable-функции состояние считывается через `val state by viewModel.uiState.collectAsStateWithLifecycle()` (см. [AppDetailsScreen.kt](app/src/main/java/com/example/vkeducation/presentation/details/AppDetailsScreen.kt)). При эмиссии нового `UiState` Compose автоматически запускает рекомпозицию изменившихся узлов UI.

## Внедрение зависимостей (DI) во ViewModel
1. В `di`-модуле (см. [RepositoryModule.kt](app/src/main/java/com/example/vkeducation/di/RepositoryModule.kt)) реализация привязывается к интерфейсу через `@Binds`:
   ```kotlin
   @Binds
   abstract fun bindAppsRepository(impl: AppsRepositoryImpl): AppsRepository
   ```
2. `AppDetailsViewModel` помечается аннотацией `@HiltViewModel`, а зависимости передаются в конструктор с `@Inject`:
   ```kotlin
   @HiltViewModel
   class AppDetailsViewModel @Inject constructor(
       private val repository: AppsRepository,
   ) : ViewModel()
   ```
3. На экране Compose экземпляр получается через `hiltViewModel()`.
