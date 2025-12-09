package com.cinetamica.controller;

import com.cinetamica.model.*;
import com.cinetamica.service.MovieService;
import com.cinetamica.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/setup")
public class SetupController {

    @Autowired
    private MovieService movieService;

    @Autowired
    private UserService userService;

    @GetMapping("/data")
    public String createTestData() {
        // Создаем тестовые фильмы
        createTestMovies();

        // Создаем админа
        createAdminUser();

        return "redirect:/?success=movies_created";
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
                500.0);
        movie1.setStatus(MovieStatus.NOW_SHOWING);
        movie1.setPosterUrl("/images/interstellar.jpg");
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
                600.0);
        movie2.setStatus(MovieStatus.NOW_SHOWING);
        movie2.setPosterUrl("/images/dune.jpg");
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
                550.0);
        movie3.setStatus(MovieStatus.COMING_SOON);
        movie3.setPosterUrl("/images/topgun.jpg");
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
                650.0);
        movie4.setStatus(MovieStatus.NOW_SHOWING);
        movie4.setPosterUrl("/images/spiderman.jpg");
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
                700.0);
        movie5.setStatus(MovieStatus.COMING_SOON);
        movie5.setPosterUrl("/images/avatar2.jpg");
        movieService.saveMovie(movie5);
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
                "Системы");
        admin.setRole(Role.ADMIN);
        userService.saveUser(admin);
    }
}
