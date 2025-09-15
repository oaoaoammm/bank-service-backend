# bank-service-backend
Java Spring Backend project with additional auth service + storage service.
Отлично 🚀 Вот шаблон README.md, который сразу заточен под твой проект. Ты сможешь заменить название, ссылки и детали под себя:

# 📦 Java Spring Backend — Auth + Storage Service

Учебный проект на **Spring Boot**: бэкенд с авторизацией (JWT, Spring Security) и сервисом хранения сообщений через **Kafka**.  
Демонстрирует работу с микросервисной архитектурой, асинхронным взаимодействием и современным стеком Java.

---

## 🛠️ Технологии

- **Java 17**
- **Spring Boot** (Web, Security, Data JPA)
- **Spring Security + JWT** — аутентификация и авторизация
- **Apache Kafka** — брокер сообщений
- **PostgreSQL** — база данных
- **Docker + Docker Compose** — инфраструктура
- **Maven/Gradle** — сборка проекта
- **Swagger/OpenAPI** — документация API

---

## 🏗️ Архитектура

![Архитектура проекта](docs/architecture.png)

- **Auth Service** — регистрация пользователей, логин, выдача JWT.  
- **Storage Service** — принимает данные и публикует события в Kafka.  
- **Consumer** — слушает топик Kafka и сохраняет данные в PostgreSQL.  

---

## 🚀 Запуск проекта

1. Клонировать репозиторий:
   ```bash
   git clone https://github.com/username/project-name.git
   cd project-name
   ```

2. Поднять инфраструктуру (Kafka, PostgreSQL):

   ```bash
   docker-compose up -d
   ```

3. Запустить приложение:

   ```bash
   ./mvnw spring-boot:run
   ```

4. Открыть Swagger:
   [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

---

## 🔐 Функционал

* Регистрация и вход пользователей с JWT
* Ролевой доступ (USER / ADMIN)
* REST API для работы с сообщениями
* Отправка сообщений в Kafka
* Асинхронное сохранение в БД через consumer

---

## ✨ Особенности реализации

* Слои разделены по best practices (Controller → Service → Repository)
* JWT + Spring Security для безопасного доступа
* Асинхронность через Kafka
* Контейнеризация сервисов (Docker Compose)
* Автоматическая документация API (Swagger)
* Тесты для ключевых компонентов (AuthService, MessageConsumer)

---

## 📂 Структура проекта

```bash
project-name/
 ├── src/
 │   ├── main/java/... # исходный код
 │   ├── test/java/... # тесты
 ├── docs/
 │   └── architecture.png
 ├── docker-compose.yml
 ├── pom.xml
 └── README.md
```

---

## 📌 План доработки (TODO)

* [ ] Добавить интеграционные тесты для Kafka
* [ ] Подключить CI/CD (GitHub Actions)
* [ ] Развернуть демо-версию в облаке

---

## 📜 Лицензия

MIT — можно использовать в учебных целях.
