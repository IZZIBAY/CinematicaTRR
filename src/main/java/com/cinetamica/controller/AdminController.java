package com.cinetamica.controller;

import com.cinetamica.model.*;
import com.cinetamica.service.MovieService;
import com.cinetamica.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private MovieService movieService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private com.cinetamica.repository.MovieRepository movieRepository;
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Movie> movies = movieService.getAllMovies();
        List<User> users = userService.findAll();
        
        model.addAttribute("moviesCount", movies.size());
        model.addAttribute("usersCount", users.size());
        model.addAttribute("movies", movies);
        
        return "admin/dashboard";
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
        // Создаем тестовые фильмы
        createTestMovies();
        
        // Создаем админа
        createAdminUser();
        
        return "redirect:/?movies=created";
    }
    
    @GetMapping("/clear-data")
    public String clearData() {
        // Удаляем все фильмы
        movieRepository.deleteAll();
        return "redirect:/admin/init-data";
    }
    
    @GetMapping("/reset-all")
    public String resetAll() {
        // Полный сброс - удаляем всё
        try {
            movieRepository.deleteAll();
            // Очищаем все данные
            System.out.println("All data cleared!");
        } catch (Exception e) {
            System.err.println("Error clearing data: " + e.getMessage());
        }
        return "redirect:/admin/init-data";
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
}
