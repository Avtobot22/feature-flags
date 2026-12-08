# Feature Flags SDK

Feature Flags SDK - клиентская библиотека для управления доступностью функций в приложениях на Kotlin и Android через конфигурацию. Она загружает флаги, проверяет ответ и предоставляет коду приложения типизированные значения. Например, новый экран можно включить для части пользователей, а затем расширить аудиторию без новой сборки приложения.

Ядро работает на JVM без зависимости от Android. Для HTTP-загрузки, Android assets и дискового кэша есть отдельные адаптеры.

## Что такое фича-флаги

Фича-флаг - это именованная настройка, по которой приложение выбирает поведение. Например, флаг `feed.redesign` определяет, показывать ли новую ленту. В коде приложение проверяет его значение и открывает нужный экран. Серверная конфигурация задаёт, включён ли флаг, а приложение содержит значение по умолчанию на случай отсутствия настройки.

Это позволяет разделить выпуск кода и включение функции. Обе версии ленты уже входят в установленное приложение, но новая становится доступна после изменения конфигурации. Сам флаг не добавляет код: для функции, которой ещё нет в приложении, по-прежнему нужен релиз.

Кроме переключателя `true`/`false`, флаг может содержать параметры. Например, вместе с включением новой ленты можно передать размер страницы или текст заголовка. SDK преобразует эти параметры в тип Kotlin, который определяет приложение.

## Зачем нужен SDK

- Постепенно выпускать функцию. Сначала открыть её небольшой доле аудитории, затем увеличить процент. При неизменных ключе пользователя и группе распределение остаётся стабильным.
- Выключать проблемную функцию через конфигурацию. Приложение вернётся к предусмотренному в коде поведению после получения обновления; скорость реакции зависит от того, когда оно загружает флаги.
- Менять настройки уже реализованной функции без пересборки: например, количество элементов на странице или подпись кнопки.
- Одинаково читать флаги в разных частях приложения. Определения задают тип и дефолты, а потребители получают готовые значения через общий интерфейс чтения.

Библиотека берёт на себя чтение и проверку конфигурации, хранение активного набора, уведомления об изменениях и оценку процентных правил. Приложение определяет, где хранится серверная конфигурация, кто её меняет и когда клиент получает обновления. Доступ к защищённым операциям по-прежнему проверяет серверная авторизация.

## Как работает система

1. Приложение объявляет определения флагов: серверный ключ, тип результата и дефолты. Для параметров оно задаёт собственный decoder.
2. Приложение создаёт `FeatureFlagsSystem`, выбирает источник JSON и политику загрузки. Можно подключить локальный файл из Android assets и постоянный кэш.
3. При вызове `manager.refresh()` SDK загружает и проверяет весь документ. Только валидная конфигурация целиком заменяет активный снимок в памяти.
4. Код приложения читает значения через `reader.get()` или наблюдает за ними через `reader.observe()`. Чтение не обращается к сети или диску. Процентное правило учитывает стабильный ключ, который передаёт приложение.

До первой успешной загрузки и для отсутствующих флагов действуют дефолты из определений. Ошибка обновления сохраняет прежнюю конфигурацию. Кэш позволяет восстановить сохранённый документ после перезапуска и, при выбранной политике, использовать его при сетевой ошибке.

Приложение само запускает обновления: создание системы и подписка на изменения не делают запросов. Поэтому изменение флага на сервере становится видимым после загрузки новой конфигурации. Правила fallback, восстановления и допустимого возраста кэша описаны в [руководстве по загрузке](docs/loading-and-observation.md) и [руководстве по кэшу](docs/cache.md).

## Документация

- [Подключение и первый запуск](docs/getting-started.md) - Gradle, выбор модулей и минимальная интеграция.
- [Флаги и параметры](docs/flags-and-parameters.md) - boolean, типизированные параметры, декодеры и дефолты.
- [Загрузка и наблюдение](docs/loading-and-observation.md) - `refresh`, fallback, ошибки, `Flow` и готовность.
- [Формат JSON](docs/json-format.md) - исходная схема, версия 2 и правила валидации.
- [Android и Retrofit](docs/android-integration.md) - сетевой запрос, assets и жизненный цикл системы.
- [Постоянный кэш](docs/cache.md) - режимы загрузки, TTL, восстановление и очистка.
- [Процентная раскатка](docs/percentage-rollout.md) - доля аудитории, контекст и стабильность распределения.

## Модули

| Модуль | Назначение |
|---|---|
| `feature-flags-core` | Определения, чтение и наблюдение, загрузка, политики fallback и кэша, процентная раскатка |
| `feature-flags-json` | Проверка JSON-конфигураций и чтение параметров |
| `feature-flags-retrofit` | Сетевой источник через Retrofit-запрос приложения |
| `feature-flags-android` | Чтение assets и хранение кэша через `AtomicFile`, Android API 21+ |

## Подключение через GitHub Packages

После выпуска релиза добавь Maven-репозиторий в `dependencyResolutionManagement.repositories` файла `settings.gradle.kts`. Для зависимостей SDK также нужны Maven Central и, в Android-проекте, Google Maven.

```kotlin
maven {
    name = "githubPackages"
    url = uri("https://maven.pkg.github.com/avtobot22/feature-flags")
    content { includeGroup("io.github.avtobot22.featureflags") }
    credentials(org.gradle.api.credentials.PasswordCredentials::class.java)
    authentication {
        create<org.gradle.authentication.http.BasicAuthentication>("basic")
    }
}
```

Для скачивания нужен логин GitHub и personal access token (classic) с правом `read:packages`. У аккаунта должен быть доступ к репозиторию. Укажи `githubPackagesUsername` и `githubPackagesPassword` в пользовательском `~/.gradle/gradle.properties` или передай через переменные `ORG_GRADLE_PROJECT_githubPackagesUsername` и `ORG_GRADLE_PROJECT_githubPackagesPassword`. В GitHub Actions можно использовать `GITHUB_TOKEN`, если у репозитория потребителя есть доступ к пакетам и workflow имеет право `packages: read`. [Документация GitHub Packages](https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-gradle-registry)

В `build.gradle.kts` приложения выбери нужные модули и подставь версию тега без `v`. Здесь `0.1.0` приведена как пример.

```kotlin
val featureFlagsVersion = "0.1.0"

dependencies {
    implementation("io.github.avtobot22.featureflags:feature-flags-json:$featureFlagsVersion")
    // Для HTTP через Retrofit
    // implementation("io.github.avtobot22.featureflags:feature-flags-retrofit:$featureFlagsVersion")
    // Для Android assets и дискового кэша
    // implementation("io.github.avtobot22.featureflags:feature-flags-android:$featureFlagsVersion")
}
```

Каждый адаптер подключает `feature-flags-core` транзитивно. Для собственного codec можно подключить только `feature-flags-core`. До первого релиза доступна [локальная сборка](#локальная-разработка).

## Первый пример

После [подключения `core` и `json`](docs/getting-started.md) этот JVM-пример можно запустить с `main()`. Для наглядности источник возвращает JSON из строки; в приложении его можно заменить [Retrofit-источником](docs/android-integration.md).

```kotlin
import io.github.avtobot22.featureflags.FallbackPolicy
import io.github.avtobot22.featureflags.Feature
import io.github.avtobot22.featureflags.FeatureFlagsSource
import io.github.avtobot22.featureflags.FeatureFlagsSystem
import io.github.avtobot22.featureflags.RefreshResult
import io.github.avtobot22.featureflags.json.JsonConfigurationCodec
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    val guestMode = Feature.boolean("dashboard.guestMode", default = false)
    val system = FeatureFlagsSystem(
        remote = FeatureFlagsSource {
            """{"featureToggles":[{"feature":"dashboard.guestMode","enabled":true}]}"""
        },
        codec = JsonConfigurationCodec,
        fallback = FallbackPolicy.Never,
    )

    println(system.reader.get(guestMode)) // false: используется default

    when (system.manager.refresh()) {
        is RefreshResult.Applied -> println(system.reader.get(guestMode)) // true
        is RefreshResult.Failure -> println("Конфигурация не обновлена")
    }
}
```

`runBlocking` в этом примере предназначен для JVM. На Android запускай обновление из coroutine scope приложения или другого владельца жизненного цикла: [пример интеграции](docs/android-integration.md).

## Локальная разработка

Нужны JDK 21, Android SDK Platform 36 и Build Tools 36.0.0. Путь к Android SDK задаётся через `ANDROID_HOME` или `sdk.dir` в локальном `local.properties`. Версии зависимостей закреплены в [version catalog](gradle/libs.versions.toml).

Для проверки собранных артефактов выполни `./gradlew publishToMavenLocal`. В приложении добавь `mavenLocal { content { includeGroup("io.github.avtobot22.featureflags") } }` в `dependencyResolutionManagement.repositories` и используй те же координаты с версией `0.0.0-SNAPSHOT`. Для работы с исходниками добавь `includeBuild("../feature-flags")` в настройки приложения. Gradle подставит локальные модули по их Maven-координатам. [Пример Composite Build](docs/getting-started.md#подключение-из-исходников)

```sh
./gradlew qualityCheck :buildSrc:validatePlugins
python3 scripts/check_repository.py
actionlint
```

`qualityCheck` запускает статический анализ, JVM-тесты, Android lint и сборку библиотек и тестового APK. Отчёты находятся в `build/reports/` корня и модулей. Скрипт проверки файлов читает пути из индекса Git; новые файлы сначала добавь в индекс. Для workflow нужен [actionlint](https://github.com/rhysd/actionlint). В Windows используй `gradlew.bat`.

На подключённом Android-устройстве или эмуляторе:

```sh
./gradlew :feature-flags-android:connectedDebugAndroidTest
```

CI выполняет эти проверки, включая instrumented tests на эмуляторе. Изменения принимаются через PR в `main`, с объединением через squash. Сообщения коммитов и заголовок PR - на английском в формате Conventional Commits, например `docs(sdk): add usage guides`.

## Выпуск релиза

Выбери следующую версию по SemVer и поставь тег `vX.Y.Z` на проверенный коммит в `main`. В командах ниже используется версия `0.1.0`. [Правила SemVer](https://semver.org/)

```sh
git tag -a v0.1.0 <commit> -m "Release v0.1.0"
git push origin refs/tags/v0.1.0
```

После отправки тега workflow `Publish SDK` запустит `qualityCheck` и `:buildSrc:validatePlugins`, затем опубликует четыре модуля под общей версией. Публикация использует штатный `GITHUB_TOKEN` с правом `packages: write`. Для каждого модуля GitHub Packages получит бинарный JAR или release AAR, JAR с исходниками, POM и Gradle Module Metadata. После завершения workflow проверь версию всех четырёх пакетов на GitHub.
