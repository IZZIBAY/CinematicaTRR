package com.cinetamica.config;

import com.cinetamica.model.*;
import com.cinetamica.repository.*;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer {
    
    @Autowired
    private MovieRepository movieRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ShowtimeRepository showtimeRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @PostConstruct
    public void init() {
        // Создаем админа, если его нет
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@cinetamica.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFirstName("Администратор");
            admin.setLastName("Системы");
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            System.out.println("✅ Админ создан: admin / admin123");
        }
        
        // Создаем тестового пользователя
        if (userRepository.findByUsername("user").isEmpty()) {
            User user = new User();
            user.setUsername("user");
            user.setEmail("user@example.com");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setFirstName("Иван");
            user.setLastName("Иванов");
            user.setRole(Role.USER);
            userRepository.save(user);
            System.out.println("✅ Пользователь создан: user / user123");
        }
        
        // Создаем фильмы, если их нет
        if (movieRepository.count() == 0) {
            createMovies();
            System.out.println("✅ Фильмы созданы!");
        }
    }
    
    private void createMovies() {
        // Фильм 1: Интерстеллар
        Movie movie1 = new Movie();
        movie1.setTitle("Интерстеллар");
        movie1.setDescription("Когда засуха, пыльные бури и вымирание угрожают человечеству, группа астронавтов отправляется в космическое путешествие через червоточину в поисках нового дома для человечества.");
        movie1.setGenre("Фантастика");
        movie1.setDuration(169);
        movie1.setDirector("Кристофер Нолан");
        movie1.setCast("Мэттью Макконахи, Энн Хэтэуэй, Джессика Честейн, Майкл Кейн");
        movie1.setReleaseYear(2014);
        movie1.setRating("PG-13");
        movie1.setTicketPrice(500.0);
        movie1.setStatus(MovieStatus.NOW_SHOWING);
        movie1.setPosterUrl("https://m.media-amazon.com/images/M/MV5BZjdkOTU3MDktN2IxOS00OGEyLWFmMjktY2FiMmZkNWIyODZiXkEyXkFqcGdeQXVyMTMxODk2OTU@._V1_SX300.jpg");
        movie1.setTrailerUrl("https://www.youtube.com/embed/zSWdZVtXT7E");
        movieRepository.save(movie1);
        createShowtimes(movie1);
        
        // Фильм 2: Дюна
        Movie movie2 = new Movie();
        movie2.setTitle("Дюна");
        movie2.setDescription("Пол Атрейдес, талантливый и многообещающий молодой человек, рожденный с великой судьбой, должен отправиться на самую опасную планету во вселенной, чтобы обеспечить будущее своей семьи и своего народа.");
        movie2.setGenre("Фантастика");
        movie2.setDuration(155);
        movie2.setDirector("Дени Вильнёв");
        movie2.setCast("Тимоти Шаламе, Ребекка Фергюсон, Оскар Айзек, Джош Бролин");
        movie2.setReleaseYear(2021);
        movie2.setRating("PG-13");
        movie2.setTicketPrice(600.0);
        movie2.setStatus(MovieStatus.NOW_SHOWING);
        movie2.setPosterUrl("https://m.media-amazon.com/images/M/MV5BN2FjNmEyNWMtYzM0ZS00NjIyLTg5YzYtYThlMGVjNzE1OGViXkEyXkFqcGdeQXVyMTkxNjUyNQ@@._V1_SX300.jpg");
        movie2.setTrailerUrl("https://www.youtube.com/embed/8g18jFHCLXk");
        movieRepository.save(movie2);
        createShowtimes(movie2);
        
        // Фильм 3: Топ Ган: Мэверик
        Movie movie3 = new Movie();
        movie3.setTitle("Топ Ган: Мэверик");
        movie3.setDescription("После более чем тридцати лет службы в качестве одного из лучших пилотов ВМС, Пит 'Мэверик' Митчелл продолжает расширять границы возможного.");
        movie3.setGenre("Боевик");
        movie3.setDuration(131);
        movie3.setDirector("Джозеф Косински");
        movie3.setCast("Том Круз, Майлз Теллер, Дженнифер Коннелли, Вэл Килмер");
        movie3.setReleaseYear(2022);
        movie3.setRating("PG-13");
        movie3.setTicketPrice(550.0);
        movie3.setStatus(MovieStatus.COMING_SOON);
        movie3.setPosterUrl("https://m.media-amazon.com/images/M/MV5BYmFlNjJlNDQtZTRiYS00MmM3LWE3OTYtODFjZDU0NTI4MDg0XkEyXkFqcGdeQXVyMTUzMTg2ODkz._V1_SX300.jpg");
        movie3.setTrailerUrl("https://www.youtube.com/embed/giXco2jaZ_4");
        movieRepository.save(movie3);
        
        // Фильм 4: Спайдер-мен: Нет пути домой
        Movie movie4 = new Movie();
        movie4.setTitle("Спайдер-мен: Нет пути домой");
        movie4.setDescription("Впервые в истории кинематографа Спайдер-мен раскрыт и больше не может отделить свою обычную жизнь от ставок супергероя.");
        movie4.setGenre("Супергерой");
        movie4.setDuration(148);
        movie4.setDirector("Джон Уоттс");
        movie4.setCast("Том Холланд, Зендая, Бенедикт Камбербэтч, Джейкоб Баталон");
        movie4.setReleaseYear(2021);
        movie4.setRating("PG-13");
        movie4.setTicketPrice(650.0);
        movie4.setStatus(MovieStatus.NOW_SHOWING);
        movie4.setPosterUrl("https://m.media-amazon.com/images/M/MV5BZWMyYzFjYTYtNTRjYi00OGExLWE2YzgtOGRmYjAxZTU3NzBiXkEyXkFqcGdeQXVyMzQ0MzA0NTM@._V1_SX300.jpg");
        movie4.setTrailerUrl("https://www.youtube.com/embed/JfVOs4VSpmA");
        movieRepository.save(movie4);
        createShowtimes(movie4);
        
        // Фильм 5: Аватар: Путь воды
        Movie movie5 = new Movie();
        movie5.setTitle("Аватар: Путь воды");
        movie5.setDescription("Джейк Салли живет со своей новой семьей на планете Пандора. Когда знакомая угроза возвращается, чтобы завершить то, что было начато ранее, Джейк должен работать с Нейтири.");
        movie5.setGenre("Фантастика");
        movie5.setDuration(192);
        movie5.setDirector("Джеймс Кэмерон");
        movie5.setCast("Сэм Уортингтон, Зои Салдана, Сигурни Уивер, Кейт Уинслет");
        movie5.setReleaseYear(2022);
        movie5.setRating("PG-13");
        movie5.setTicketPrice(700.0);
        movie5.setStatus(MovieStatus.COMING_SOON);
        movie5.setPosterUrl("https://m.media-amazon.com/images/M/MV5BYjhiNjBlODctY2ZiOC00YjVlLWFlNzAtNTVhNzM1YjI1NzMxXkEyXkFqcGdeQXVyMjQxNTE1MDA@._V1_SX300.jpg");
        movie5.setTrailerUrl("https://www.youtube.com/embed/d9MyW72ELq0");
        movieRepository.save(movie5);
        
        // Фильм 6: Бэтмен
        Movie movie6 = new Movie();
        movie6.setTitle("Бэтмен");
        movie6.setDescription("Когда в Готэме начинается волна убийств, направленная на элиту города, Бэтмен должен расследовать скрытую коррупцию и столкнуться со своим темным прошлым.");
        movie6.setGenre("Супергерой");
        movie6.setDuration(176);
        movie6.setDirector("Мэтт Ривз");
        movie6.setCast("Роберт Паттинсон, Зои Кравиц, Пол Дано, Джеффри Райт");
        movie6.setReleaseYear(2022);
        movie6.setRating("PG-13");
        movie6.setTicketPrice(580.0);
        movie6.setStatus(MovieStatus.NOW_SHOWING);
        movie6.setPosterUrl("https://m.media-amazon.com/images/M/MV5BOGE2NWUwMDItMjA4Yi00N2Y3LWJjMzEtMDJjZTMzZTdlZGE5XkEyXkFqcGdeQXVyODk4OTc3MTY@._V1_SX300.jpg");
        movie6.setTrailerUrl("https://www.youtube.com/embed/mqqft2x_Aa4");
        movieRepository.save(movie6);
        createShowtimes(movie6);
    }
    
    private void createShowtimes(Movie movie) {
        // Создаем расписание на ближайшие дни
        LocalDateTime now = LocalDateTime.now();
        
        for (int day = 0; day < 7; day++) {
            // Утренний сеанс (10:00)
            Showtime morning = new Showtime();
            morning.setMovie(movie);
            morning.setStartTime(now.plusDays(day).withHour(10).withMinute(0).withSecond(0));
            morning.setHallNumber(1);
            morning.setTotalSeats(100);
            morning.setAvailableSeats(100);
            showtimeRepository.save(morning);
            
            // Дневной сеанс (14:30)
            Showtime afternoon = new Showtime();
            afternoon.setMovie(movie);
            afternoon.setStartTime(now.plusDays(day).withHour(14).withMinute(30).withSecond(0));
            afternoon.setHallNumber(2);
            afternoon.setTotalSeats(150);
            afternoon.setAvailableSeats(150);
            showtimeRepository.save(afternoon);
            
            // Вечерний сеанс (18:00)
            Showtime evening = new Showtime();
            evening.setMovie(movie);
            evening.setStartTime(now.plusDays(day).withHour(18).withMinute(0).withSecond(0));
            evening.setHallNumber(1);
            evening.setTotalSeats(100);
            evening.setAvailableSeats(100);
            showtimeRepository.save(evening);
            
            // Ночной сеанс (21:30)
            Showtime night = new Showtime();
            night.setMovie(movie);
            night.setStartTime(now.plusDays(day).withHour(21).withMinute(30).withSecond(0));
            night.setHallNumber(2);
            night.setTotalSeats(150);
            night.setAvailableSeats(150);
            showtimeRepository.save(night);
        }
    }
}

