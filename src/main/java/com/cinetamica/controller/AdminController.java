package com.cinetamica.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.cinetamica.model.BookingStatus;
import com.cinetamica.model.Movie;
import com.cinetamica.model.MovieStatus;
import com.cinetamica.model.Role;
import com.cinetamica.model.Showtime;
import com.cinetamica.model.TicketStatus;
import com.cinetamica.model.User;
import com.cinetamica.repository.BookingRepository;
import com.cinetamica.repository.ShowtimeRepository;
import com.cinetamica.repository.TicketRepository;
import com.cinetamica.service.MovieService;
import com.cinetamica.service.UserService;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private MovieService movieService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private com.cinetamica.repository.MovieRepository movieRepository;
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private ShowtimeRepository showtimeRepository;
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        try {
            System.out.println("📊 Загрузка админ-панели...");
            
            List<Movie> movies = movieService.getAllMovies();
            System.out.println("  - Фильмов найдено: " + (movies != null ? movies.size() : 0));
            
            List<User> users = userService.findAll();
            System.out.println("  - Пользователей найдено: " + (users != null ? users.size() : 0));
            
            // Подсчет активных броней (PENDING статус)
            long activeBookingsCount = bookingRepository.findByStatus(BookingStatus.PENDING).size();
            System.out.println("  - Активных броней: " + activeBookingsCount);
            
            // Подсчет проданных билетов (ACTIVE статус)
            long soldTicketsCount = ticketRepository.findByStatus(TicketStatus.ACTIVE).size();
            System.out.println("  - Проданных билетов: " + soldTicketsCount);
            
            model.addAttribute("moviesCount", movies != null ? movies.size() : 0);
            model.addAttribute("usersCount", users != null ? users.size() : 0);
            model.addAttribute("activeBookingsCount", activeBookingsCount);
            model.addAttribute("soldTicketsCount", soldTicketsCount);
            model.addAttribute("movies", movies != null ? movies : java.util.Collections.emptyList());
            
            System.out.println("✅ Админ-панель загружена успешно");
            return "admin/dashboard";
        } catch (Exception e) {
            System.err.println("❌ Ошибка в админ-панели: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "Ошибка загрузки данных: " + e.getMessage());
            model.addAttribute("moviesCount", 0);
            model.addAttribute("usersCount", 0);
            model.addAttribute("activeBookingsCount", 0);
            model.addAttribute("soldTicketsCount", 0);
            model.addAttribute("movies", java.util.Collections.emptyList());
            return "admin/dashboard";
        }
    }
    
    @GetMapping("/movies")
    public String moviesManagement(Model model) {
        List<Movie> movies = movieService.getAllMovies();
        model.addAttribute("movies", movies);
        return "admin/movies";
    }
    
    @GetMapping("/movies/add")
    public String addMovieForm(Model model) {
        model.addAttribute("movie", new Movie());
        return "admin/movie-form";
    }
    
    @PostMapping("/movies/add")
    public String addMovie(@ModelAttribute Movie movie) {
        movieService.saveMovie(movie);
        return "redirect:/admin/movies?success=true";
    }
    
    @GetMapping("/init-data")
    public String initTestData() {
        try {
        // Создаем тестовые фильмы
        createTestMovies();
        
        // Создаем админа
        createAdminUser();
        
        return "redirect:/admin/dashboard?seeded=true";
        } catch (Exception e) {
            System.err.println("❌ Ошибка при создании тестовых данных: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/admin/dashboard?error=true";
        }
    }
    
    @PostMapping("/clear-data")
    public String clearData() {
        // Удаляем все фильмы
        movieRepository.deleteAll();
        return "redirect:/admin/dashboard?cleared=true";
    }
    
    @PostMapping("/reset-all")
    public String resetAll() {
        // Полный сброс - удаляем всё
        try {
            movieRepository.deleteAll();
            createTestMovies();
            createAdminUser();
            // Очищаем все данные
            System.out.println("All data reset!");
        } catch (Exception e) {
            System.err.println("Error clearing data: " + e.getMessage());
            return "redirect:/admin/dashboard?error=reset";
        }
        return "redirect:/admin/dashboard?reset=true";
    }
    
    private void createTestMovies() {
        // Проверяем, есть ли уже фильмы
        if (!movieService.getAllMovies().isEmpty()) {
            return; // Фильмы уже созданы
        }
        
        // Фильм 1
        Movie movie1 = new Movie(
            "Интерстеллар",
            "Когда засуха, пыльные бури и вымирание угрожают человечеству, таинственный портал в космосе открывает путь к путешествию за пределы нашей галактики.",
            "Фантастика",
            169,
            "Кристофер Нолан",
            "Мэттью Макконахи, Энн Хэтэуэй, Джессика Честейн",
            2014,
            "PG-13",
            500.0
        );
        movie1.setStatus(MovieStatus.NOW_SHOWING);
        movie1.setPosterUrl("https://m.media-amazon.com/images/M/MV5BZjdkOTU3MDktN2IxOS00OGEyLWFmMjktY2FiMmZkNWIyODZiXkEyXkFqcGdeQXVyMTMxODk2OTU@._V1_.jpg");
        movieService.saveMovie(movie1);
        
        // Фильм 2
        Movie movie2 = new Movie(
            "Дюна",
            "Пол Атрейдес, талантливый и многообещающий молодой человек, рожденный с великой судьбой, которую он не может понять.",
            "Фантастика",
            155,
            "Дени Вильнёв",
            "Тимоти Шаламе, Ребекка Фергюсон, Оскар Айзек",
            2021,
            "PG-13",
            600.0
        );
        movie2.setStatus(MovieStatus.NOW_SHOWING);
        movie2.setPosterUrl("https://m.media-amazon.com/images/M/MV5BN2FjNmEyNWMtYzM0ZS00NjIyLTg5YzYtYThlMGVjNzE1OGViXkEyXkFqcGdeQXVyMTkxNjUyNQ@@._V1_.jpg");
        movieService.saveMovie(movie2);
        
        // Фильм 3
        Movie movie3 = new Movie(
            "Топ Ган: Мэверик",
            "После более чем тридцати лет службы в качестве одного из лучших пилотов ВМС, Пит 'Мэверик' Митчелл находится там, где он принадлежит.",
            "Боевик",
            131,
            "Джозеф Косински",
            "Том Круз, Майлз Теллер, Дженнифер Коннелли",
            2022,
            "PG-13",
            550.0
        );
        movie3.setStatus(MovieStatus.COMING_SOON);
        movie3.setPosterUrl("https://m.media-amazon.com/images/M/MV5BMmIwZDMyYWUtNTU0ZS00ODJhLTg2ZmEtMTk5ZmYzODcxODYxXkEyXkFqcGdeQXVyMTEyMjM2NDc2._V1_.jpg");
        movieService.saveMovie(movie3);
        
        // Фильм 4
        Movie movie4 = new Movie(
            "Спайдер-мен: Нет пути домой",
            "Питер Паркер просит доктора Стрэнджа помочь сделать так, чтобы мир забыл, что он Спайдер-мен.",
            "Супергерой",
            148,
            "Джон Уоттс",
            "Том Холланд, Зендая, Бенедикт Камбербэтч",
            2021,
            "PG-13",
            650.0
        );
        movie4.setStatus(MovieStatus.NOW_SHOWING);
        movie4.setPosterUrl("https://m.media-amazon.com/images/M/MV5BZWMyYzFjYTYtNTRjYi00OGExLWE2YzgtOGRmYjAxZTU3NzBiXkEyXkFqcGdeQXVyODE5NzE3OTE@._V1_.jpg");
        movieService.saveMovie(movie4);
        
        // Фильм 5
        Movie movie5 = new Movie(
            "Аватар: Путь воды",
            "Джейк Салли живет со своей семьей на планете Пандора. Когда знакомая угроза возвращается, чтобы завершить то, что было начато ранее.",
            "Фантастика",
            192,
            "Джеймс Кэмерон",
            "Сэм Уортингтон, Зои Салдана, Сигурни Уивер",
            2022,
            "PG-13",
            700.0
        );
        movie5.setStatus(MovieStatus.COMING_SOON);
        movie5.setPosterUrl("https://m.media-amazon.com/images/M/MV5BYjhiNjBlODctY2ZiOC00YjVlLWFlNzAtNTVhNzM1YjI1NzMxXkEyXkFqcGdeQXVyMjQxNTE1MDA@._V1_.jpg");
        movieService.saveMovie(movie5);
        
        // Фильм 6
        Movie movie6 = new Movie(
            "Бэтмен",
            "Когда в Готэме начинается волна убийств, Бэтмен должен расследовать скрытую коррупцию и связаться с самим собой.",
            "Супергерой",
            176,
            "Мэтт Ривз",
            "Роберт Паттинсон, Зои Кравиц, Пол Дано",
            2022,
            "PG-13",
            580.0
        );
        movie6.setStatus(MovieStatus.NOW_SHOWING);
        movie6.setPosterUrl("https://m.media-amazon.com/images/M/MV5BOGE2NWUwMDItMjA4Yi00N2Y3LWJjMzEtMDJjZTMzZTdlZGE5XkEyXkFqcGdeQXVyODk4OTc3MTY@._V1_.jpg");
        movieService.saveMovie(movie6);
        
        // Фильм 7 - Начало
        Movie movie7 = new Movie(
            "Начало",
            "Вор, который крадет корпоративные секреты через использование технологии совместного сновидения, получает обратную задачу - внедрить идею в ум генерального директора.",
            "Фантастика",
            148,
            "Кристофер Нолан",
            "Леонардо ДиКаприо, Джозеф Гордон-Левитт, Эллен Пейдж",
            2010,
            "PG-13",
            450.0
        );
        movie7.setStatus(MovieStatus.NOW_SHOWING);
        movie7.setPosterUrl("https://m.media-amazon.com/images/M/MV5BMjAxMzY3NjcxNF5BMl5BanBnXkFtZTcwNTI5OTM0Mw@@._V1_.jpg");
        movieService.saveMovie(movie7);

        // Фильм 8 - Оппенгеймер
        Movie movie8 = new Movie(
            "Оппенгеймер",
            "История жизни американского физика-теоретика Дж. Роберта Оппенгеймера, руководителя Манхэттенского проекта по созданию атомной бомбы.",
            "Биография",
            180,
            "Кристофер Нолан",
            "Киллиан Мерфи, Эмили Блант, Мэтт Деймон",
            2023,
            "R",
            650.0
        );
        movie8.setStatus(MovieStatus.NOW_SHOWING);
        movie8.setPosterUrl("https://m.media-amazon.com/images/M/MV5BMDBmYTZjNjUtN2M1MS00MTQ2LTk2ODgtNzc2M2QyZGE5NTVjXkEyXkFqcGdeQXVyNzAwMjU2MTY@._V1_.jpg");
        movieService.saveMovie(movie8);

        // Фильм 9 - Мстители: Финал
        Movie movie9 = new Movie(
            "Мстители: Финал",
            "После разрушительных событий в 'Войне бесконечности', Мстители собираются в последний раз, чтобы отменить действия Таноса и восстановить баланс во вселенной.",
            "Супергерой",
            181,
            "Энтони и Джо Руссо",
            "Роберт Дауни мл., Крис Эванс, Скарлетт Йоханссон",
            2019,
            "PG-13",
            600.0
        );
        movie9.setStatus(MovieStatus.NOW_SHOWING);
        movie9.setPosterUrl("https://m.media-amazon.com/images/M/MV5BMTc5MDE2ODcwNV5BMl5BanBnXkFtZTgwMzI2NzQ2NzM@._V1_.jpg");
        movieService.saveMovie(movie9);

        // Фильм 10 - Джон Уик 4
        Movie movie10 = new Movie(
            "Джон Уик 4",
            "Джон Уик находит способ победить Правление. Но прежде чем он сможет обрести свободу, Уик должен сразиться с новым врагом с могущественными союзниками.",
            "Боевик",
            169,
            "Чад Стахелски",
            "Киану Ривз, Донни Йен, Билл Скарсгард",
            2023,
            "R",
            580.0
        );
        movie10.setStatus(MovieStatus.COMING_SOON);
        movie10.setPosterUrl("https://m.media-amazon.com/images/M/MV5BMDExZGMyOTMtMDgyYi00NGIwLWJhMTEtOTdkZGFjNmZiMTEwXkEyXkFqcGdeQXVyMjM4NTM5NDgx._V1_.jpg");
        movieService.saveMovie(movie10);

        // Фильм 11 - Матрица: Воскрешения
        Movie movie11 = new Movie(
            "Матрица: Воскрешения",
            "Возвращение в мир двух реальностей: одна — повседневная жизнь, другая — то, что скрывается за ней.",
            "Фантастика",
            148,
            "Лана Вачовски",
            "Киану Ривз, Кэрри-Энн Мосс, Яхья Абдул-Матин II",
            2021,
            "R",
            480.0
        );
        movie11.setStatus(MovieStatus.COMING_SOON);
        movie11.setPosterUrl("https://m.media-amazon.com/images/M/MV5BMGJkNDJlZWUtOGM1Ny00YjNkLThiM2QtY2ZjMzQxMTIxNWNmXkEyXkFqcGdeQXVyMDM2NDM2MQ@@._V1_.jpg");
        movieService.saveMovie(movie11);

        // Фильм 12 - Темный рыцарь
        Movie movie12 = new Movie(
            "Темный рыцарь",
            "Когда угроза, известная как Джокер, обрушивается на людей Готэма, Бэтмен должен принять одно из величайших психологических и физических испытаний.",
            "Супергерой",
            152,
            "Кристофер Нолан",
            "Кристиан Бэйл, Хит Леджер, Аарон Экхарт",
            2008,
            "PG-13",
            480.0
        );
        movie12.setStatus(MovieStatus.COMING_SOON);
        movie12.setPosterUrl("https://m.media-amazon.com/images/M/MV5BMTMxNTMwODM0NF5BMl5BanBnXkFtZTcwODAyMTk2Mw@@._V1_.jpg");
        movieService.saveMovie(movie12);

        // Фильм 13 - Барби
        Movie movie13 = new Movie(
            "Барби",
            "Барби и Кен прекрасно проводят время в красочном и кажущемся идеальным мире Барбиленда.",
            "Комедия",
            114,
            "Грета Гервиг",
            "Марго Робби, Райан Гослинг, Уилл Феррелл",
            2023,
            "PG-13",
            520.0
        );
        movie13.setStatus(MovieStatus.COMING_SOON);
        movie13.setPosterUrl("https://m.media-amazon.com/images/M/MV5BNjU3N2QxNzYtMjk1NC00MTc4LTk1NTQtMmUxNTljM2I0NDA5XkEyXkFqcGdeQXVyODE5NzE3OTE@._V1_.jpg");
        movieService.saveMovie(movie13);

        // Фильм 14 - Стражи Галактики 3
        Movie movie14 = new Movie(
            "Стражи Галактики 3",
            "Команда Стражей отправляется на миссию, которая, если не будет успешно завершена, может привести к концу Стражей такими, какими мы их знаем.",
            "Супергерой",
            150,
            "Джеймс Ганн",
            "Крис Прэтт, Зои Салдана, Дэйв Батиста",
            2023,
            "PG-13",
            550.0
        );
        movie14.setStatus(MovieStatus.COMING_SOON);
        movie14.setPosterUrl("https://m.media-amazon.com/images/M/MV5BMDgxOTdjMzYtZGQxMS00ZTAzLWI4Y2UtMTQzN2VlYjYyZWRiXkEyXkFqcGdeQXVyMTkxNjUyNQ@@._V1_.jpg");
        movieService.saveMovie(movie14);

        // Фильм 15 - Гарри Поттер и Философский камень
        Movie movie15 = new Movie(
            "Гарри Поттер и Философский камень",
            "Осиротевший мальчик поступает в школу волшебства, где узнаёт правду о себе, своей семье и ужасном зле.",
            "Фэнтези",
            152,
            "Крис Коламбус",
            "Дэниел Рэдклифф, Руперт Гринт, Эмма Уотсон",
            2001,
            "PG",
            420.0
        );
        movie15.setStatus(MovieStatus.COMING_SOON);
        movie15.setPosterUrl("https://m.media-amazon.com/images/M/MV5BNmQ0ODBhMjUtNDRhOC00MGQzLTk5MTAtZDliODg5NmU5MjZhXkEyXkFqcGdeQXVyNDUyOTg3Njg@._V1_.jpg");
        movieService.saveMovie(movie15);
    }
    
    private void createAdminUser() {
        // Проверяем, есть ли уже админ
        if (userService.findByUsername("admin").isPresent()) {
            return; // Админ уже создан
        }
        
        User admin = new User(
            "admin",
            "admin@cinetamica.com",
            "admin123",
            "Администратор",
            "Системы"
        );
        admin.setRole(Role.ADMIN);
        userService.saveUser(admin);
    }
    
    // Управление пользователями
    @GetMapping("/users")
    public String usersManagement(Model model) {
        List<User> users = userService.findAll();
        model.addAttribute("users", users);
        return "admin/users";
    }
    
    @PostMapping("/users/{id}/toggle-lock")
    public String toggleUserLock(@PathVariable Long id) {
        User user = userService.findById(id)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        
        if (user.getAccountLocked() != null && user.getAccountLocked()) {
            user.unlock();
        } else {
            user.lock();
        }
        
        // Используем updateProfile, чтобы не перекодировать пароль
        userService.updateProfile(user);
        return "redirect:/admin/users?success=true";
    }
    
    // Сброс пароля пользователя администратором
    @GetMapping("/users/{id}/reset-password")
    public String resetPasswordPage(@PathVariable Long id, Model model) {
        User user = userService.findById(id)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        model.addAttribute("user", user);
        return "admin/reset-password";
    }
    
    @PostMapping("/users/{id}/reset-password")
    public String resetPassword(@PathVariable Long id,
                               @RequestParam("newPassword") String newPassword,
                               @RequestParam("confirmPassword") String confirmPassword,
                               Model model) {
        try {
            User user = userService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
            
            // Проверка совпадения паролей
            if (!newPassword.equals(confirmPassword)) {
                model.addAttribute("error", "Пароли не совпадают");
                model.addAttribute("user", user);
                return "admin/reset-password";
            }
            
            // Проверка минимальной длины пароля
            if (newPassword.length() < 6) {
                model.addAttribute("error", "Пароль должен содержать минимум 6 символов");
                model.addAttribute("user", user);
                return "admin/reset-password";
            }
            
            // Устанавливаем новый пароль (админ может сбросить пароль без старого)
            user.setPassword(userService.getPasswordEncoder().encode(newPassword));
            user.setPasswordChangedAt(java.time.LocalDateTime.now());
            userService.updateProfile(user);
            
            return "redirect:/admin/users?passwordReset=true&userId=" + id;
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка при сбросе пароля: " + e.getMessage());
            User user = userService.findById(id).orElse(null);
            if (user != null) {
                model.addAttribute("user", user);
            }
            return "admin/reset-password";
        }
    }
    
    // Смена пароля админа
    @GetMapping("/change-password")
    public String changePasswordPage(Model model) {
        return "admin/change-password";
    }
    
    @PostMapping("/change-password")
    public String changePassword(@RequestParam("oldPassword") String oldPassword,
                                @RequestParam("newPassword") String newPassword,
                                @RequestParam("confirmPassword") String confirmPassword,
                                Model model) {
        try {
            // Получаем текущего пользователя из сессии
            org.springframework.security.core.Authentication auth = 
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            User currentUser = (User) auth.getPrincipal();
            
            // Загружаем актуального пользователя из БД
            User user = userService.findById(currentUser.getId())
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
            
            // Проверка старого пароля
            if (!userService.getPasswordEncoder().matches(oldPassword, user.getPassword())) {
                model.addAttribute("error", "Неверный текущий пароль");
                return "admin/change-password";
            }
            
            // Проверка совпадения новых паролей
            if (!newPassword.equals(confirmPassword)) {
                model.addAttribute("error", "Новые пароли не совпадают");
                return "admin/change-password";
            }
            
            // Проверка минимальной длины пароля
            if (newPassword.length() < 6) {
                model.addAttribute("error", "Пароль должен содержать минимум 6 символов");
                return "admin/change-password";
            }
            
            // Устанавливаем новый пароль (для админа без ограничений по времени)
            user.setPassword(userService.getPasswordEncoder().encode(newPassword));
            user.setPasswordChangedAt(java.time.LocalDateTime.now());
            userService.updateProfile(user);
            
            // Обновляем пользователя в сессии
            org.springframework.security.authentication.UsernamePasswordAuthenticationToken newAuth = 
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                    user, auth.getCredentials(), auth.getAuthorities());
            org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(newAuth);
            
            return "redirect:/admin/dashboard?passwordChanged=true";
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка при смене пароля: " + e.getMessage());
            return "admin/change-password";
        }
    }
    
    // Детальная информация о фильме с бронями и билетами
    @GetMapping("/movies/{id}/details")
    public String movieDetails(@PathVariable Long id, Model model) {
        Movie movie = movieService.findById(id)
                .orElseThrow(() -> new RuntimeException("Фильм не найден"));
        
        // Получаем все сеансы для этого фильма
        List<Showtime> showtimes = showtimeRepository.findByMovieId(id);
        
        // Для каждого сеанса получаем брони и билеты
        for (Showtime showtime : showtimes) {
            // Получаем брони для сеанса
            List<com.cinetamica.model.Booking> bookings = bookingRepository.findByShowtimeId(showtime.getId());
            // Инициализируем пользователей в бронях
            for (com.cinetamica.model.Booking booking : bookings) {
                if (booking.getUser() != null) {
                    booking.getUser().getUsername(); // Инициализация
                }
            }
            showtime.setBookings(bookings);
            
            // Получаем билеты для сеанса
            List<com.cinetamica.model.Ticket> tickets = ticketRepository.findByShowtimeId(showtime.getId());
            // Инициализируем пользователей в билетах
            for (com.cinetamica.model.Ticket ticket : tickets) {
                if (ticket.getUser() != null) {
                    ticket.getUser().getUsername(); // Инициализация
                }
            }
            showtime.setTickets(tickets);
        }
        
        model.addAttribute("movie", movie);
        model.addAttribute("showtimes", showtimes);
        return "admin/movie-details";
    }
}
