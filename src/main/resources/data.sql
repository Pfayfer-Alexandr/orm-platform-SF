-- Demo data for orm-platform
-- Users
INSERT INTO users (id, name, email, role, phone) VALUES
(1, 'Иван Иванов', 'ivan@example.com', 'TEACHER', '+79001234567'),
(2, 'Мария Петрова', 'maria@example.com', 'STUDENT', '+79001234568'),
(3, 'Алексей Сидоров', 'alexey@example.com', 'STUDENT', '+79001234569'),
(4, 'Елена Кузнецова', 'elena@example.com', 'ADMIN', '+79001234570')
ON CONFLICT (id) DO NOTHING;

-- Profiles
INSERT INTO profiles (id, user_id, bio, avatar_url, phone) VALUES
(1, 1, 'Опытный преподаватель по Java и Hibernate', 'https://example.com/avatars/ivan.jpg', '+79001234567'),
(2, 2, 'Студент, изучающий ORM и Spring Data JPA', 'https://example.com/avatars/maria.jpg', '+79001234568')
ON CONFLICT (id) DO NOTHING;

-- Categories
INSERT INTO categories (id, name, description) VALUES
(1, 'Программирование', 'Курсы по разработке ПО'),
(2, 'Базы данных', 'Курсы по работе с БД и SQL')
ON CONFLICT (id) DO NOTHING;

-- Courses
INSERT INTO courses (id, title, description, start_date, duration_weeks, category_id, teacher_id) VALUES
(1, 'Основы Hibernate', 'Изучение ORM и Hibernate с нуля', '2026-01-15', 8, 1, 1),
(2, 'Spring Data JPA в деталях', 'Продвинутый курс по Spring Data JPA', '2026-02-01', 6, 1, 1),
(3, 'Проектирование баз данных', 'Принципы проектирования реляционных БД', '2026-03-01', 10, 2, 1)
ON CONFLICT (id) DO NOTHING;

-- Modules for course 1
INSERT INTO modules (id, course_id, title, description, order_index) VALUES
(1, 1, 'Введение в ORM', 'Основы объектно-реляционного отображения', 1),
(2, 1, 'Сущности и связи', 'Работа с @Entity, @Id, связями между сущностями', 2)
ON CONFLICT (id) DO NOTHING;

-- Lessons for module 1
INSERT INTO lessons (id, module_id, title, content, video_url, order_index) VALUES
(1, 1, 'Что такое ORM', 'Обзор концепций ORM и преимущества использования', 'https://example.com/videos/orm-intro.mp4', 1),
(2, 1, 'Hibernate основы', 'Настройка Hibernate, SessionFactory, сессии', 'https://example.com/videos/hibernate-basics.mp4', 2)
ON CONFLICT (id) DO NOTHING;

-- Lessons for module 2
INSERT INTO lessons (id, module_id, title, content, video_url, order_index) VALUES
(3, 2, 'Один ко многим', 'Связь @OneToMany и @ManyToOne', 'https://example.com/videos/one-to-many.mp4', 1),
(4, 2, 'Многие ко многим', 'Связь @ManyToMany и промежуточные таблицы', 'https://example.com/videos/many-to-many.mp4', 2)
ON CONFLICT (id) DO NOTHING;

-- Assignments
INSERT INTO assignments (id, lesson_id, title, description, due_date, max_score) VALUES
(1, 1, 'Домашнее задание 1', 'Создать простую сущность User с аннотациями JPA', '2026-01-25 23:59:59', 100),
(2, 3, 'Домашнее задание 2', 'Реализовать связь Course - Module с каскадным сохранением', '2026-02-10 23:59:59', 100)
ON CONFLICT (id) DO NOTHING;

-- Enrollments
INSERT INTO enrollments (id, user_id, course_id, enroll_date, status) VALUES
(1, 2, 1, '2026-01-10 09:00:00', 'ACTIVE'),
(2, 3, 1, '2026-01-12 10:30:00', 'ACTIVE'),
(3, 2, 2, '2026-01-20 14:00:00', 'ACTIVE')
ON CONFLICT (id) DO NOTHING;

-- Submissions
INSERT INTO submissions (id, assignment_id, student_id, submitted_at, content, score, feedback, status) VALUES
(1, 1, 2, '2026-01-24 20:00:00', 'public class User { @Id Long id; String name; }', 85, 'Хорошая работа, но добавьте аннотацию @Entity', 'GRADED'),
(2, 1, 3, '2026-01-25 15:30:00', '@Entity public class User { ... }', NULL, NULL, 'SUBMITTED')
ON CONFLICT (id) DO NOTHING;

-- Quiz for module 2
INSERT INTO quizzes (id, module_id, title, time_limit_minutes) VALUES
(1, 2, 'Тест по связям сущностей', 30)
ON CONFLICT (id) DO NOTHING;

-- Questions
INSERT INTO questions (id, quiz_id, text, type) VALUES
(1, 1, 'Какая аннотация указывает на первичный ключ?', 'SINGLE_CHOICE'),
(2, 1, 'Какие типы связей существуют в JPA?', 'MULTIPLE_CHOICE')
ON CONFLICT (id) DO NOTHING;

-- Answer options
INSERT INTO answer_options (id, question_id, text, is_correct) VALUES
(1, 1, '@Id', true),
(2, 1, '@Entity', false),
(3, 1, '@Table', false),
(4, 1, '@Column', false),
(5, 2, 'OneToOne', true),
(6, 2, 'OneToMany', true),
(7, 2, 'ManyToOne', true),
(8, 2, 'ManyToMany', true),
(9, 2, 'Transient', false)
ON CONFLICT (id) DO NOTHING;

-- Quiz submissions
INSERT INTO quiz_submissions (id, quiz_id, student_id, taken_at, score, passed) VALUES
(1, 1, 2, '2026-02-01 10:00:00', 80, true),
(2, 1, 3, '2026-02-02 11:00:00', 40, false)
ON CONFLICT (id) DO NOTHING;

-- Course reviews
INSERT INTO course_reviews (id, course_id, student_id, rating, comment, created_at) VALUES
(1, 1, 2, 5, 'Отличный курс, всё доступно объяснено', '2026-02-05 12:00:00'),
(2, 1, 3, 4, 'Понравился курс, но хочется больше практики', '2026-02-06 14:30:00')
ON CONFLICT (id) DO NOTHING;

-- Tags
INSERT INTO tags (id, name) VALUES
(1, 'Java'),
(2, 'Hibernate'),
(3, 'Spring'),
(4, 'JPA')
ON CONFLICT (id) DO NOTHING;

-- Course tags (many-to-many)
INSERT INTO course_tag (course_id, tag_id) VALUES
(1, 1),
(1, 2),
(2, 1),
(2, 3),
(3, 2),
(3, 4)
ON CONFLICT (course_id, tag_id) DO NOTHING;
