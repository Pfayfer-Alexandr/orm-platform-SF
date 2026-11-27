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

## Запуск через Docker Compose

1. Убедитесь, что установлены [Docker](https://www.docker.com/) и [Docker Compose](https://docs.docker.com/compose/).
2. В корне проекта выполните:

```bash
docker compose up -d
```

Это запустит контейнер PostgreSQL с настройками, совпадающими с `src/main/resources/application.properties`:

- Хост: `localhost`
- Порт: `5432`
- Имя БД: `orm_platform`
- Логин: `ormplatform`
- Пароль: `ormplatform_pass`

## Запуск приложения (Spring Boot)

После запуска базы данных соберите и запустите приложение:

```bash
mvn spring-boot:run
```

Приложение будет доступно на порту `8080` (базовый путь `/api`):

- `GET/POST/DELETE /api/courses` — курсы
- `GET/POST/DELETE /api/courses/{id}/full` — полная структура курса
- `GET/POST/DELETE /api/modules` — модули
- `GET/POST/DELETE /api/lessons` — уроки
- `GET/POST/DELETE /api/assignments` — задания
- `PUT /api/submissions/{id}/grade` — оценка решения
- `GET/POST /api/submissions` — решения
- `GET/POST/DELETE /api/quizzes` — тесты
- `POST /api/quiz-submissions` — прохождение теста
- `GET/POST/DELETE /api/enrollments` — запись на курс
- `GET/POST/DELETE /api/course-reviews` — отзывы
- `GET/POST/DELETE /api/categories` — категории
- `GET/POST/DELETE /api/tags` — теги
- `GET/POST/DELETE /api/users` — пользователи
- `GET/POST /api/profiles` — профили
- `GET/POST/DELETE /api/questions` — вопросы теста
- `POST /api/answer-options` — варианты ответа

## Запуск тестов

Все интеграционные тесты используют встраиваемую базу H2 в памяти (через `AbstractIntegrationTest`), поэтому отдельный PostgreSQL для тестов не требуется.

```bash
mvn test
```

Ожидаемый результат: `BUILD SUCCESS`, все тесты проходят (зелёный прогон).

## Структура проекта

```
src/main/java/com/ormplatform/
├── entity/          # 15 JPA-сущностей
├── exception/       # кастомные исключения
├── repository/      # Spring Data JPA репозитории
├── service/         # сервисный слой с бизнес-логикой
├── web/             # REST-контроллеры, DTO, глобальный обработчик исключений
└── OrmPlatformApplication.java
src/test/java/com/ormplatform/
└── ...              # интеграционные тесты (@SpringBootTest + H2)
```
