# orm-platform

Учебный проект платформы онлайн-курсов на базе **Java 17, Spring Boot 3.x, Spring Data JPA, Hibernate, PostgreSQL** и **Maven**. Реализованы 15 JPA-сущностей, REST API, сервисный слой с бизнес-логикой, глобальная обработка исключений, валидация входящих данных и интеграционные тесты (H2 в памяти для тестов).

## Стек технологий

- Java 17
- Spring Boot 3.x
- Spring Data JPA / Hibernate
- PostgreSQL (через Docker Compose)
- H2 (встраиваемая БД для тестов)
- Jakarta Validation
- Maven
- JUnit 5 + AssertJ (интеграционные тесты)

## Архитектура и сущности

Проект следует многослойной архитектуре: controller -> service -> repository -> entity.

### Сущности (15 шт.)

| Сущность | Описание |
|----------|----------|
| `User` | Пользователь (студент / преподаватель / админ) |
| `Profile` | Профиль пользователя (1-1 с User) |
| `Course` | Курс (принадлежит категории и преподавателю) |
| `Category` | Категория курсов |
| `Enrollment` | Запись студента на курс (User <-> Course, уникальная пара) |
| `Module` | Модуль курса (Course -> Module, 1-М) |
| `Lesson` | Урок в модуле (Module -> Lesson, 1-М) |
| `Assignment` | Задание к уроку (Lesson -> Assignment, 1-М) |
| `Submission` | Решение задания студентом (Assignment + Student, уникальная пара) |
| `Quiz` | Тест в конце модуля (Module <-> Quiz, 1-1) |
| `Question` | Вопрос теста (Quiz -> Question, 1-М) |
| `AnswerOption` | Вариант ответа (Question -> AnswerOption, 1-М) |
| `QuizSubmission` | Прохождение теста студентом (Quiz + Student) |
| `CourseReview` | Отзыв о курсе (Course + Student, уникальная пара) |
| `Tag` | Тег курса (Course <-> Tag, М-М) |

### Связи

- `User` 1:1 `Profile` (каскадное удаление)
- `User` 1:M `Course` (курсы преподавателя)
- `User` 1:M `Enrollment` (записи студента)
- `User` 1:M `Submission` (решения студента)
- `User` 1:M `QuizSubmission` (прохождения тестов студента)
- `User` 1:M `CourseReview` (отзывы студента)
- `Category` 1:M `Course`
- `Course` 1:M `Module` (каскад + orphanRemoval)
- `Course` 1:M `Enrollment`
- `Course` 1:M `CourseReview`
- `Course` M:M `Tag` (через таблицу `course_tag`)
- `Module` 1:M `Lesson` (каскад + orphanRemoval)
- `Module` 1:1 `Quiz` (каскад + orphanRemoval)
- `Lesson` 1:M `Assignment` (каскад + orphanRemoval)
- `Assignment` 1:M `Submission` (каскад + orphanRemoval)
- `Quiz` 1:M `Question` (каскад + orphanRemoval)
- `Quiz` 1:M `QuizSubmission`

Все коллекции связанных объектов загружаются лениво (`FetchType.LAZY`). Для чтения полной структуры курса с модулями используется `JOIN FETCH`.

## Профили конфигурации и переменные окружения

В приложении настроены следующие Spring профили:
- **`dev`** (по умолчанию): использует PostgreSQL с параметрами из переменных окружения.
- **`test`**: использует встраиваемую базу данных H2 в памяти (`MODE=PostgreSQL`) для автоматических тестов.

### Переменные окружения для подключения к БД:
- `DB_URL` (по умолчанию: `jdbc:postgresql://localhost:5432/orm_platform`)
- `DB_USER` (по умолчанию: `orm_platform`)
- `DB_PASSWORD` (по умолчанию: `ormplatform_pass`)

Активация профиля через командную строку:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## Предзаполнение данных (data.sql)

При запуске приложения (`spring.sql.init.mode=always`) автоматически выполняется скрипт `src/main/resources/data.sql`, который наполняет базу данных демонстрационными данными:
- Пользователи (преподаватель, студенты, админ)
- Профили пользователей
- Категории и курсы
- Модули, уроки и задания
- Записи на курсы (Enrollments)
- Решения заданий (Submissions)
- Тесты, вопросы, варианты ответов
- Отзывы о курсах и теги

## Запуск через Docker Compose и Docker

1. Убедитесь, что установлены [Docker](https://www.docker.com/) и [Docker Compose](https://docs.docker.com/compose/).
2. Запустите PostgreSQL через docker-compose:

```bash
docker compose up -d
```

3. Сборка и запуск приложения с помощью многоэтапного (multi-stage) Dockerfile (JDK 17 сборка, JRE 17 Alpine запуск):

```bash
docker build -t orm-platform .
docker run -p 8080:8080 --env DB_URL=jdbc:postgresql://host.docker.internal:5432/orm_platform orm-platform
```

## Эндпоинты REST API

Приложение доступно на порту `8080` (базовый путь `/api`):

- **Курсы**: `GET/POST/DELETE /api/courses`, `GET/POST/DELETE /api/courses/{id}/full` (полная структура курса)
- **Модули**: `GET/POST/DELETE /api/modules`
- **Уроки**: `GET/POST/DELETE /api/lessons`
- **Задания**: `GET/POST/DELETE /api/assignments`
- **Решения**: `GET/POST /api/submissions`, `PUT /api/submissions/{id}/grade`
- **Тесты**: `GET/POST/DELETE /api/quizzes`, `POST /api/quiz-submissions`
- **Записи**: `GET/POST/DELETE /api/enrollments`
- **Отзывы**: `GET/POST/DELETE /api/course-reviews`
- **Категории**: `GET/POST/DELETE /api/categories`
- **Теги**: `GET/POST/DELETE /api/tags`
- **Пользователи**: `GET/POST/DELETE /api/users`
- **Профили**: `GET/POST /api/profiles`
- **Вопросы**: `GET/POST/DELETE /api/questions`
- **Варианты ответов**: `POST /api/answer-options`

## Запуск тестов

Все интеграционные тесты используют профиль `test` и встраиваемую базу H2 в памяти:

```bash
mvn test
```

Ожидаемый результат: `BUILD SUCCESS`, все тесты успешно проходят.

## Структура проекта

```
src/main/java/com/ormplatform/
├── entity/          # 15 JPA-сущностей
├── exception/       # кастомные исключения
├── repository/      # Spring Data JPA репозитории
├── service/         # сервисный слой с бизнес-логикой
├── web/             # REST-контроллеры, DTO, глобальный обработчик исключений
└── OrmPlatformApplication.java
src/main/resources/
├── application.properties
├── application-dev.properties
├── application-test.properties
└── data.sql
src/test/java/com/ormplatform/
└── ...              # интеграционные тесты (@SpringBootTest + H2)
```

