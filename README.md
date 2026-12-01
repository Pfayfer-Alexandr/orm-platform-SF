# orm-platform

Учебный проект платформы онлайн-курсов на базе Java 17, Spring Boot 3.x, Spring Data JPA, Hibernate, PostgreSQL и Maven. Реализованы 15 JPA-сущностей, REST API, сервисный слой с бизнес-логикой, глобальная обработка исключений, валидация входящих данных и 28 тестов (интеграционные тесты и юнит-тесты на Mockito).

## Стек технологий

- Java 17
- Spring Boot 3.x
- Spring Data JPA / Hibernate
- PostgreSQL (через Docker Compose)
- H2 (встраиваемая БД для тестов)
- Mockito (модульные тесты)
- Jakarta Validation
- Maven
- JUnit 5 + AssertJ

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
- dev (по умолчанию): использует PostgreSQL с параметрами из переменных окружения.
- test: использует встраиваемую базу данных H2 в памяти (`MODE=PostgreSQL`) для автоматических тестов, при этом инициализация `data.sql` отключена (`spring.sql.init.mode=never`), чтобы интеграционные тесты работали на чистой БД H2.

### Переменные окружения:
- `DB_URL` (по умолчанию: `jdbc:postgresql://localhost:5432/orm_platform`)
- `DB_USER` (по умолчанию: `orm_platform`)
- `DB_PASSWORD` (по умолчанию: `ormplatform_pass`)
- `SPRING_PROFILES_ACTIVE` (активация профиля, например `dev` или `test`)

Активация профиля через командную строку:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```


## Предзаполнение данных (data.sql)

При запуске приложения в профиле `dev` или по умолчанию (`spring.sql.init.mode=always`) автоматически выполняется скрипт `src/main/resources/data.sql`, который наполняет базу данных демонстрационными данными (в профиле `test` инициализация `data.sql` отключена через `spring.sql.init.mode=never`):
- Пользователи (преподаватель, студенты, админ)
- Профили пользователей
- Категории и курсы
- Модули, уроки и задания
- Записи на курсы (Enrollments)
- Решения заданий (Submissions)
- Тесты, вопросы, варианты ответов
- Отзывы о курсах и теги

## Запуск через Docker и Docker Compose

1. Убедитесь, что установлены Docker и Docker Compose.
2. Запустите PostgreSQL через docker-compose:

```bash
docker compose up -d
```

3. Сборка и запуск приложения с помощью многоэтапного (multi-stage) Dockerfile (JDK 17 сборка, JRE 17 Alpine запуск):

```bash
docker build -t orm-platform .
docker run -p 8080:8080 -e DB_URL=jdbc:postgresql://host.docker.internal:5432/orm_platform -e DB_USER=orm_platform -e DB_PASSWORD=ormplatform_pass -e SPRING_PROFILES_ACTIVE=dev orm-platform
```

## Эндпоинты REST API

Приложение доступно на порту `8080` (базовый путь `/api`):

- Курсы:
  - `GET /api/courses` - получить все курсы
  - `GET /api/courses/{id}` - получить курс по ID
  - `GET /api/courses/{id}/full` - получить полную структуру курса
  - `POST /api/courses` - создать курс
  - `PUT /api/courses/{id}` - обновить курс
  - `DELETE /api/courses/{id}` - удалить курс
- Модули:
  - `GET /api/modules/{id}` - получить модуль по ID
  - `GET /api/modules/courses/{courseId}` - получить модули по курсу
  - `POST /api/modules` - создать модуль
  - `DELETE /api/modules/{id}` - удалить модуль
- Уроки:
  - `GET /api/lessons/{id}` - получить урок по ID
  - `GET /api/lessons/modules/{moduleId}` - получить уроки по модулю
  - `POST /api/lessons` - создать урок
  - `DELETE /api/lessons/{id}` - удалить урок
- Задания:
  - `GET /api/assignments` - получить все задания
  - `GET /api/assignments/{id}` - получить задание по ID
  - `GET /api/assignments/lessons/{lessonId}` - получить задания по уроку
  - `POST /api/assignments` - создать задание
  - `DELETE /api/assignments/{id}` - удалить задание
- Решения:
  - `GET /api/submissions/assignments/{assignmentId}` - получить решения по заданию
  - `GET /api/submissions/students/{studentId}` - получить решения по студенту
  - `POST /api/submissions` - отправить решение
  - `PUT /api/submissions/{id}/grade` - оценить решение
- Тесты:
  - `GET /api/quizzes/{id}` - получить тест по ID
  - `GET /api/quizzes/modules/{moduleId}` - получить тест по модулю
  - `POST /api/quizzes` - создать тест
  - `DELETE /api/quizzes/{id}` - удалить тест
  - `POST /api/quiz-submissions` - пройти тест
  - `GET /api/quiz-submissions/quizzes/{quizId}` - получить прохождения тестов по тесту
  - `GET /api/quiz-submissions/students/{studentId}` - получить прохождения тестов по студенту
- Записи:
  - `GET /api/enrollments/courses/{courseId}/students` - получить студентов курса
  - `GET /api/enrollments/students/{studentId}/courses` - получить курсы студента
  - `POST /api/enrollments` - записаться на курс
  - `DELETE /api/enrollments/{courseId}/students/{studentId}` - отменить запись
- Отзывы:
  - `GET /api/course-reviews/courses/{courseId}` - получить отзывы по курсу
  - `GET /api/course-reviews/students/{studentId}` - получить отзывы по студенту
  - `POST /api/course-reviews` - оставить отзыв
- Категории:
  - `GET /api/categories` - получить все категории
  - `GET /api/categories/{id}` - получить категорию по ID
  - `POST /api/categories` - создать категорию
  - `DELETE /api/categories/{id}` - удалить категорию
- Теги:
  - `GET /api/tags` - получить все теги
  - `GET /api/tags/{id}` - получить тег по ID
  - `POST /api/tags` - создать тег
  - `DELETE /api/tags/{id}` - удалить тег
- Пользователи:
  - `GET /api/users` - получить всех пользователей
  - `GET /api/users/{id}` - получить пользователя по ID
  - `GET /api/users/email/{email}` - получить пользователя по email
  - `GET /api/users/role/{role}` - получить пользователей по роли
  - `POST /api/users` - создать пользователя
- Профили:
  - `GET /api/profiles/{id}` - получить профиль по ID
  - `GET /api/profiles/users/{userId}` - получить профиль по пользователю
  - `POST /api/profiles` - создать профиль
- Вопросы:
  - `GET /api/questions/{id}` - получить вопрос по ID
  - `GET /api/questions/quizzes/{quizId}` - получить вопросы по тесту
  - `POST /api/questions` - создать вопрос
  - `DELETE /api/questions/{id}` - удалить вопрос
- Варианты ответов:
  - `POST /api/answer-options` - создать вариант ответа

## Запуск тестов

Всего реализовано 28 тестов (интеграционные тесты и юнит-тесты на Mockito), использующих профиль `test` и встраиваемую базу H2 в памяти:

```bash
mvn test
```

Ожидаемый результат: `BUILD SUCCESS`, все 28 тестов успешно проходят.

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
└── ...              # интеграционные и юнит-тесты
```

