# Tat Finance Tracker

Tat Finance Tracker — веб-приложение для учёта личных финансов.

Проект позволяет пользователю управлять счетами, категориями, бюджетами и транзакциями, отслеживать расходы, фильтровать операции и получать уведомления при приближении к лимиту бюджета.

## Возможности

* Регистрация и авторизация пользователей
* Аутентификация через Spring Security
* Управление финансовыми счетами
* Архивация и удаление счетов
* Создание, редактирование и удаление категорий
* Загрузка иконок для категорий
* Создание, редактирование и удаление транзакций
* Фильтрация транзакций по категории, типу и дате
* Просмотр последних транзакций по счёту
* Управление бюджетами
* Email-уведомления при достижении лимита бюджета
* Получение и кэширование курсов валют
* Профиль пользователя с возможностью редактирования данных
* Веб-интерфейс на Thymeleaf

## Стек технологий

* Java 17
* Spring Boot
* Spring MVC
* Spring Security
* Spring Data JPA
* Hibernate
* PostgreSQL
* Thymeleaf
* Maven
* Lombok
* MapStruct
* Spring Mail
* HTML / CSS / JavaScript

## Структура проекта

```text
src/main/java/com/example/TatFinance
├── config        # Конфигурация приложения и безопасности
├── controller    # MVC-контроллеры
├── dto           # DTO-объекты
├── entity        # JPA-сущности
├── enums         # Перечисления
├── exception     # Пользовательские исключения
├── form          # Формы запросов
├── mapper        # MapStruct-мапперы
├── repository    # Spring Data JPA репозитории
├── security      # Классы для работы с авторизацией
└── service       # Бизнес-логика
```

```text
src/main/resources
├── static        # CSS, JavaScript и статические файлы
├── templates     # HTML-шаблоны Thymeleaf
├── application.properties
└── application.yaml
```

## Основные страницы

* `/` — главная страница
* `/signUp` — регистрация
* `/signIn` — вход
* `/profile` — профиль пользователя
* `/accounts` — список счетов
* `/categories` — список категорий
* `/transactions` — список транзакций
* `/transactions/create` — создание транзакции
* `/budgets` — список бюджетов
* `/budgets/create` — создание бюджета

## Запуск проекта

### 1. Клонировать репозиторий

```bash
git clone https://github.com/Arsenyprogram/tat-finance-tracker.git
cd tat-finance-tracker
```

### 2. Создать базу данных PostgreSQL

```sql
CREATE DATABASE tat_finance;
```

### 3. Настроить переменные окружения

Проект использует PostgreSQL и SMTP-настройки для отправки email-уведомлений.

Пример переменных окружения:

```env
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/tat_finance
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=your_password

USERNAME_EMAIL=your_email@gmail.com
USERNAME_PASSWORD=your_app_password
```

Важно: реальные пароли, токены и ключи нельзя хранить в репозитории.

### 4. Собрать проект

```bash
./mvnw clean package
```

### 5. Запустить приложение

```bash
./mvnw spring-boot:run
```

После запуска приложение будет доступно по адресу:

```text
http://localhost:8080
```

## Что реализовано в проекте

В этом проекте реализована классическая архитектура Spring Boot приложения:

* контроллеры принимают HTTP-запросы;
* сервисы содержат бизнес-логику;
* репозитории работают с базой данных;
* сущности описывают таблицы;
* DTO и формы используются для передачи данных;
* Spring Security отвечает за авторизацию;
* Thymeleaf используется для отображения страниц.


## Безопасность

В проекте не должны храниться реальные пароли, токены, email-пароли и другие секретные данные.

Для локальной разработки рекомендуется использовать переменные окружения или отдельный локальный конфигурационный файл, который не попадает в Git.
