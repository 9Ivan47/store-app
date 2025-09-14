# Store App - Spring Boot Application

Тестовое задание для позиции Junior Spring Developer

## 🚀 Описание проекта

Spring Boot приложение для управления товарами с аутентификацией пользователей.

## 📦 Установка и запуск
1. Клонируйте репозиторий: 
```bash
   git clone https://github.com/9Ivan47/store-app.git
   cd store-app
``` 
2. Создайте БД PostgreSQL: `CREATE DATABASE store_app;`
3. Скопируйте `application.yml.example` в `application.yml`
4. Настройте данные для подключения к БД в `application.yml`
5. Запустите: `mvn spring-boot:run`

Приложение доступно: http://localhost:8080

## 🔐 Система аутентификации:

- Регистрация новых пользователей: http://localhost:8080 (кнопка "Sign Up")
- Роли: USER и ADMIN
- Защищенные API endpoints
- После входа доступен Swagger UI

## 📖 API Endpoints

### 1. GET /api/products - Получить все товары с фильтрацией
**Параметры:**
- `page` - номер страницы (default: 0)
- `size` - размер страницы (default: 10)
- `minPrice` - минимальная цена (optional)
- `maxPrice` - максимальная цена (optional)
- `category` - категория товара (optional)
- `sort` - сортировка (example: `price,asc`, `title,desc`)

**Пример:**
- `GET /api/products?page=0&size=5&minPrice=100&maxPrice=500&category=electronics&sort=price,asc`

### 2. GET /api/products/{id} - Получить товар по ID
**Параметры:**
- `id` - ID товара (path variable)

**Пример:**
- `GET /api/products/1`

### 3. POST /api/products - Создать новый товар
**Тело запроса (JSON):**
```json
{
  "id": 0,
  "title": "Product Name",
  "price": 99.99,
  "description": "Product description",
  "category": "electronics",
  "image": "https://example.com/image.jpg",
  "rating": {
    "rate": 4.9,
    "count": 500
  }
}
```
### 4. PUT /api/products/{id} - Обновить товар
**Параметры:**
- `id` - ID товара (path variable)
**Тело запроса (JSON):** - аналогично POST

### 5. DELETE /api/products/{id} - Удалить товар
**Параметры:**
- `id` - ID товара (path variable)

### 6. GET /api/products/categories - Получить все категории
**Параметры:** `нет`

**Пример:**
- `GET /api/products/categories`

### 7. GET /api/products/category/{categoryName} - Товары по категории
**Параметры:**
- `categoryName` - название категории (path variable)
- `page` - номер страницы (default: 0)
- `size` - размер страницы (default: 10)

**Пример:**
- `GET /api/products/category/electronics?page=0&size=5`

### 8. POST /api/products/import - Импорт товаров из внешнего API
**Доступ:** `Только для ADMIN`

**Параметры:** `нет`

**Тело запроса:** `нет`

**Пример:**
- `POST /api/products/import`

### 9. GET /api/products/sorted - Получить отсортированные товары
**Параметры:**
- `priceSort` - сортировка по цене: lowest (по возрастанию), highest (по убыванию)
- `categorySort` - сортировка по категории: a-z (A-Z), z-a (Z-A)

**Примеры:**
- `GET /api/products/sorted?priceSort=lowest`
- `GET /api/products/sorted?categorySort=a-z`
- `GET /api/products/sorted?priceSort=highest&categorySort=z-a`

## 🗃️ База данных
**Основные таблицы:**
- `users` - пользователи
- `roles` - роли (USER, ADMIN)
- `user_roles` - связь пользователей и ролей
- `products` - товары
- `categories` - категории

## 📚 Документация
**Полная документация API доступна после авторизации:**

- `Swagger UI: http://localhost:8080/swagger-ui.html`
- `OpenAPI: http://localhost:8080/v3/api-docs`

## 🛠️ Технологический стек
### Backend
- **Spring Boot 3.5.5** - основной фреймворк
- **Spring Security** - аутентификация и авторизация
- **Spring Data JPA** - работа с базой данных
- **Spring Web** - REST API
### База данных
- **PostgreSQL 17** - основная production база данных
- **H2 Database** - in-memory база для тестирования
### Документация
- **Springdoc OpenAPI 3** - Swagger UI документация
- **Swagger/OpenAPI 3** - спецификация API
### Утилиты и инструменты
- **Lombok** - сокращение boilerplate кода
- **MapStruct** - маппинг DTO и entity
- **Thymeleaf** - шаблонизация для веб-интерфейса
### Тестирование
- **JUnit 5** - модульное тестирование
- **Mockito** - мокирование зависимостей
### Сборка и разработка
- **Maven** - система сборки
- **Java 21** - язык программирования
- **IntelliJ IDEA Ultimate** - среда разработки
### Безопасность
- **BCrypt** - хэширование паролей
- **JWT** - токены аутентификации

## 👨‍💻 Разработчик
Бурулёв Иван

Email: burulev_2003@mail.ru

GitHub: 9Ivan47

### Тестовое задание для Soft Logic