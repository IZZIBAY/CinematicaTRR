# Инструкции по запуску проекта Cinetamica

## 🚀 Быстрый старт

### Вариант 1: С Maven (рекомендуется)
```bash
# Установите Maven, если его нет
# macOS: brew install maven
# Ubuntu: sudo apt install maven
# Windows: скачайте с https://maven.apache.org/

# Перейдите в папку проекта
cd /Users/macook/Desktop/cinetamica

# Запустите проект
mvn spring-boot:run
```

### Вариант 2: С IDE (IntelliJ IDEA / Eclipse)
1. Откройте папку проекта в IDE
2. Дождитесь загрузки зависимостей Maven
3. Найдите класс `CinetamicaApplication.java`
4. Запустите его как Java Application

### Вариант 3: Скомпилированный JAR
```bash
# Соберите проект
mvn clean package

# Запустите JAR файл
java -jar target/cinetamica-0.0.1-SNAPSHOT.jar
```

## 🌐 Доступ к приложению

После запуска приложение будет доступно по адресу:
- **Основной сайт**: http://localhost:8080
- **H2 Console**: http://localhost:8080/h2-console

## 👤 Тестовые данные

### Создание тестовых данных:
1. Запустите приложение
2. Перейдите по адресу: http://localhost:8080/admin/init-data
3. Тестовые фильмы и админ будут созданы автоматически

### Тестовые аккаунты:
- **Админ**: admin / admin123
- **Пользователь**: создайте через регистрацию

## 📱 Основные функции

### Для пользователей:
- ✅ Регистрация и авторизация
- ✅ Просмотр каталога фильмов
- ✅ Бронирование мест
- ✅ Покупка билетов
- ✅ Управление профилем
- ✅ История покупок
- ✅ Загрузка фото профиля

### Для администраторов:
- ✅ Панель управления
- ✅ Управление фильмами
- ✅ Статистика пользователей

## 🛠 Технические детали

- **Java**: 17+
- **Spring Boot**: 3.2.0
- **База данных**: H2 (в памяти)
- **Frontend**: Bootstrap 5 + Thymeleaf
- **Безопасность**: Spring Security

## 🔧 Настройка

### Изменение порта:
Отредактируйте `src/main/resources/application.properties`:
```properties
server.port=8080
```

### Настройка базы данных:
```properties
# H2 (по умолчанию)
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.username=sa
spring.datasource.password=password
```

## 🐛 Решение проблем

### Ошибка "Port already in use":
```bash
# Найдите процесс на порту 8080
lsof -i :8080

# Завершите процесс
kill -9 <PID>
```

### Ошибки компиляции:
```bash
# Очистите кэш
mvn clean

# Пересоберите
mvn compile
```

### Проблемы с зависимостями:
```bash
# Обновите зависимости
mvn dependency:resolve
```

## 📁 Структура проекта

```
cinetamica/
├── src/main/java/com/cinetamica/
│   ├── CinetamicaApplication.java      # Главный класс
│   ├── config/
│   │   └── SecurityConfig.java        # Настройки безопасности
│   ├── controller/                     # Контроллеры
│   ├── model/                         # Модели данных
│   ├── repository/                    # Репозитории
│   └── service/                       # Сервисы
├── src/main/resources/
│   ├── templates/                     # HTML шаблоны
│   ├── static/                        # CSS, JS, изображения
│   └── application.properties         # Настройки
├── pom.xml                           # Maven конфигурация
└── README.md                         # Документация
```

## 🎯 Демонстрация функций

1. **Регистрация**: http://localhost:8080/auth/register
2. **Каталог фильмов**: http://localhost:8080/movies
3. **Профиль**: http://localhost:8080/profile
4. **История билетов**: http://localhost:8080/booking/history
5. **Админ панель**: http://localhost:8080/admin/dashboard

## 📞 Поддержка

Если возникли проблемы:
1. Проверьте версию Java (должна быть 17+)
2. Убедитесь, что порт 8080 свободен
3. Проверьте логи приложения в консоли
4. Убедитесь, что все зависимости загружены

---

**Удачного использования Cinetamica! 🍿🎬**

