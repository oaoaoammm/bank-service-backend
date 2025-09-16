# bank-service-backend
Java Spring Backend project with additional auth service + storage service.
# Java Spring Backend — Auth + Storage Service

Пет-проект на **Spring Boot**: бэкенд с авторизацией (JWT, Spring Security) и сервисом хранения сообщений через **Kafka**.  
Демонстрирует работу с микросервисной архитектурой, асинхронным взаимодействием и современным стеком Java.

---

## Технологии

- **Java 21**
- **Spring Boot** (Web, Security, Data JPA)
- **Spring Security + JWT** — аутентификация и авторизация
- **Apache Kafka** — брокер сообщений
- **PostgreSQL** — база данных
- **Docker + Docker Compose** — инфраструктура
- **Gradle** — сборка проекта
- **Swagger** — документация API

---

## Архитектура

- **Основное приложение** - основная бизнес-логика, эндпоинты(создание пользователя, создание банковского аккаунта пользователем, пополнение, снятие, перевод на другой аккаунт(комиссия 10%). Также пользователь может добавить другого пользователя в друзья, за это комиссия перевода уменьшается до 7%. Все операции тоже сохраняются в бд и их можно получить.
- **Auth Service** — логин, выдача JWT, проверка роли пользователя(CLIENT, ADMIN), выдача доступа к эндпоинтам основного приложения
- **Storage Service** — принимает данные,слушает топик Kafka и сохраняет данные в PostgreSQL. 

---

## Запуск проекта

1. Клонировать репозиторий:
   ```bash
   git clone https://github.com/username/project-name.git
   cd project-name
   ```

2. Поднять инфраструктуру (Kafka, PostgreSQL):

   ```bash
   docker-compose up -d
   cd api-storage-service
   docker-compose up -d
   cd ..
   cd api-gateway-service
   docker-compose up -d
   ```

3. Любым способом запустить все сервисы(presentation:Application, api-storage-service:Application, api-gateway-service:Application)

4. Открыть Swagger:
   [http://localhost:8081/swagger-ui/index.html](http://localhost:8081/swagger-ui/index.html)

---

## Функционал

* Регистрация и вход пользователей с JWT
* Ролевой доступ (USER / ADMIN)
* REST API для работы с сообщениями
* Отправка сообщений в Kafka
* Асинхронное сохранение в БД через consumer

---

## Особенности реализации

* Слои разделены по best practices (Controller → Service → Repository)
* JWT + Spring Security для безопасного доступа
* Асинхронность через Kafka
* Контейнеризация сервисов (Docker Compose)
* Автоматическая документация API (Swagger)
