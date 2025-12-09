package com.cinetamica.config;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.cinetamica.model.Movie;
import com.cinetamica.model.MovieStatus;
import com.cinetamica.model.Role;
import com.cinetamica.model.Showtime;
import com.cinetamica.model.User;
import com.cinetamica.repository.MovieRepository;
import com.cinetamica.repository.ShowtimeRepository;
import com.cinetamica.repository.UserRepository;

import jakarta.annotation.PostConstruct;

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
        movie1.setPosterUrl("https://image.tmdb.org/t/p/w500/zva9FoeUxM2o7Pqkge4HQpsulOo.jpg"); // Интерстеллар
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
        movie2.setPosterUrl("https://image.tmdb.org/t/p/w500/d5NXSklXo0qyIYkgV94XAgMIckC.jpg"); // Дюна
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
        movie3.setPosterUrl("/images/topgun.jpg"); // Топ Ган: Мэверик (используем локальное)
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
        movie4.setPosterUrl("https://image.tmdb.org/t/p/w500/1g0dhYtq4irTY1GPXvft6k4YLjm.jpg"); // Спайдер-мен: Нет пути домой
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
        movie5.setPosterUrl("https://image.tmdb.org/t/p/w500/t6HIqrRAclMCA60NsSmeqe9RmNV.jpg"); // Аватар: Путь воды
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
        movie6.setPosterUrl("https://image.tmdb.org/t/p/w500/b0PlSFdDwbyK0bf5Hy7vJq3uZzI.jpg"); // Бэтмен
        movie6.setTrailerUrl("https://www.youtube.com/embed/mqqft2x_Aa4");
        movieRepository.save(movie6);
        createShowtimes(movie6);
        
        // Фильм 7: Оппенгеймер
        Movie movie7 = new Movie();
        movie7.setTitle("Оппенгеймер");
        movie7.setDescription("История жизни Дж. Роберта Оппенгеймера, физика, чья работа над Манхэттенским проектом привела к созданию атомной бомбы.");
        movie7.setGenre("Драма");
        movie7.setDuration(180);
        movie7.setDirector("Кристофер Нолан");
        movie7.setCast("Киллиан Мерфи, Эмили Блант, Мэтт Дэймон, Роберт Дауни мл.");
        movie7.setReleaseYear(2023);
        movie7.setRating("R");
        movie7.setTicketPrice(650.0);
        movie7.setStatus(MovieStatus.NOW_SHOWING);
        movie7.setPosterUrl("https://image.tmdb.org/t/p/w500/8Gxv8gSFCU0XGDykEGv7zR1n2ua.jpg"); // Оппенгеймер
        movie7.setTrailerUrl("https://www.youtube.com/embed/uYPbbksJxIg");
        movieRepository.save(movie7);
        createShowtimes(movie7);
        
        // Фильм 8: Барби
        Movie movie8 = new Movie();
        movie8.setTitle("Барби");
        movie8.setDescription("Живя в Барбиленде, Барби открывает, что не все идеально, и отправляется в реальный мир, чтобы найти истинное счастье.");
        movie8.setGenre("Комедия");
        movie8.setDuration(114);
        movie8.setDirector("Грета Гервиг");
        movie8.setCast("Марго Робби, Райан Гослинг, Америка Феррера, Кейт МакКиннон");
        movie8.setReleaseYear(2023);
        movie8.setRating("PG-13");
        movie8.setTicketPrice(550.0);
        movie8.setStatus(MovieStatus.NOW_SHOWING);
        movie8.setPosterUrl("https://image.tmdb.org/t/p/w500/iuFNMS8U5cb6xfzi51Dbkovj7vM.jpg"); // Барби
        movie8.setTrailerUrl("https://www.youtube.com/embed/pBk4NYhWNMM");
        movieRepository.save(movie8);
        createShowtimes(movie8);
        
        // Фильм 9: Веном 2
        Movie movie9 = new Movie();
        movie9.setTitle("Веном 2");
        movie9.setDescription("Эдди Брок пытается приспособиться к жизни с Веномом, симбиотом, дающим ему сверхчеловеческие способности.");
        movie9.setGenre("Супергерой");
        movie9.setDuration(97);
        movie9.setDirector("Энди Серкис");
        movie9.setCast("Том Харди, Вуди Харрельсон, Мишель Уильямс, Наоми Харрис");
        movie9.setReleaseYear(2021);
        movie9.setRating("PG-13");
        movie9.setTicketPrice(600.0);
        movie9.setStatus(MovieStatus.NOW_SHOWING);
        movie9.setPosterUrl("https://image.tmdb.org/t/p/w500/1MJNcPZy46Htxkfd2S5XJgBh7rK.jpg"); // Веном 2
        movie9.setTrailerUrl("https://www.youtube.com/embed/-ezfi6FQ8Ds");
        movieRepository.save(movie9);
        createShowtimes(movie9);
        
        // Фильм 10: Заклятие: Дьявол заставил меня сделать это
        Movie movie10 = new Movie();
        movie10.setTitle("Заклятие: Дьявол заставил меня сделать это");
        movie10.setDescription("Одержимость демонами и убийства преследуют семью в этом новом захватывающем триллере ужасов.");
        movie10.setGenre("Ужасы");
        movie10.setDuration(111);
        movie10.setDirector("Майкл Чавес");
        movie10.setCast("Вера Фармига, Патрик Уилсон, Руири О'Коннор");
        movie10.setReleaseYear(2021);
        movie10.setRating("R");
        movie10.setTicketPrice(580.0);
        movie10.setStatus(MovieStatus.COMING_SOON);
        movie10.setPosterUrl("https://image.tmdb.org/t/p/w500/qi6Edc1OPcyENecGtz8TF0DUr9e.jpg"); // Заклятие: Дьявол заставил меня сделать это (обновленный URL)
        movie10.setTrailerUrl("https://www.youtube.com/embed/h9Q4zZS2v1k");
        movieRepository.save(movie10);
        
        // Фильм 11: Мстители: Финал
        Movie movie11 = new Movie();
        movie11.setTitle("Мстители: Финал");
        movie11.setDescription("Оставшиеся в живых Мстители собираются вместе для финальной битвы с Таносом в эпическом заключении.");
        movie11.setGenre("Супергерой");
        movie11.setDuration(181);
        movie11.setDirector("Энтони Руссо, Джо Руссо");
        movie11.setCast("Роберт Дауни мл., Крис Эванс, Марк Руффало, Крис Хемсворт");
        movie11.setReleaseYear(2019);
        movie11.setRating("PG-13");
        movie11.setTicketPrice(700.0);
        movie11.setStatus(MovieStatus.NOW_SHOWING);
        movie11.setPosterUrl("https://image.tmdb.org/t/p/w500/or06FN3Dka5tukK1e9sl16pB3iy.jpg"); // Мстители: Финал
        movie11.setTrailerUrl("https://www.youtube.com/embed/TcMBFSGVi1c");
        movieRepository.save(movie11);
        createShowtimes(movie11);
        
        // Фильм 12: Джокер
        Movie movie12 = new Movie();
        movie12.setTitle("Джокер");
        movie12.setDescription("История происхождения одного из самых известных злодеев в комиксах - Джокера.");
        movie12.setGenre("Драма");
        movie12.setDuration(122);
        movie12.setDirector("Тодд Филлипс");
        movie12.setCast("Хоакин Феникс, Роберт Де Ниро, Зази Битц");
        movie12.setReleaseYear(2019);
        movie12.setRating("R");
        movie12.setTicketPrice(600.0);
        movie12.setStatus(MovieStatus.NOW_SHOWING);
        movie12.setPosterUrl("https://image.tmdb.org/t/p/w500/udDclJoHjfjb8Ekgsd4FDteOkCU.jpg"); // Джокер
        movie12.setTrailerUrl("https://www.youtube.com/embed/zAGVQLHvwOY");
        movieRepository.save(movie12);
        createShowtimes(movie12);
        
        // Фильм 13: Черная пантера: Ваканда навсегда
        Movie movie13 = new Movie();
        movie13.setTitle("Черная пантера: Ваканда навсегда");
        movie13.setDescription("Народ Ваканды борется за защиту своей нации после смерти короля Т'Чаллы.");
        movie13.setGenre("Супергерой");
        movie13.setDuration(161);
        movie13.setDirector("Райан Куглер");
        movie13.setCast("Летиша Райт, Лупита Нионго, Данай Гурира, Уинстон Дьюк");
        movie13.setReleaseYear(2022);
        movie13.setRating("PG-13");
        movie13.setTicketPrice(650.0);
        movie13.setStatus(MovieStatus.NOW_SHOWING);
        movie13.setPosterUrl("https://image.tmdb.org/t/p/w500/sv1xJUazXeYqALzczSZ3O6nkH75.jpg"); // Черная пантера: Ваканда навсегда
        movie13.setTrailerUrl("https://www.youtube.com/embed/_Z3QKkl1WyM");
        movieRepository.save(movie13);
        createShowtimes(movie13);
        
        // Фильм 14: Форсаж 10
        Movie movie14 = new Movie();
        movie14.setTitle("Форсаж 10");
        movie14.setDescription("Доминик Торетто и его семья должны противостоять самому смертоносному противнику, которого они когда-либо встречали.");
        movie14.setGenre("Боевик");
        movie14.setDuration(141);
        movie14.setDirector("Луи Летерье");
        movie14.setCast("Вин Дизель, Мишель Родригес, Тайриз Гибсон, Джейсон Момоа");
        movie14.setReleaseYear(2023);
        movie14.setRating("PG-13");
        movie14.setTicketPrice(620.0);
        movie14.setStatus(MovieStatus.NOW_SHOWING);
        movie14.setPosterUrl("https://image.tmdb.org/t/p/w500/fiVW06jE7z9nO1pa2fJYdHqJ4P.jpg"); // Форсаж 10
        movie14.setTrailerUrl("https://www.youtube.com/embed/aOb15GVFZxU");
        movieRepository.save(movie14);
        createShowtimes(movie14);
        
        // Фильм 15: Начало
        Movie movie15 = new Movie();
        movie15.setTitle("Начало");
        movie15.setDescription("Вор, специализирующийся на краже секретов через технологии общих сновидений, получает задание внедрить идею в подсознание цели.");
        movie15.setGenre("Фантастика");
        movie15.setDuration(148);
        movie15.setDirector("Кристофер Нолан");
        movie15.setCast("Леонардо ДиКаприо, Марион Котийяр, Том Харди, Эллиот Пейдж");
        movie15.setReleaseYear(2010);
        movie15.setRating("PG-13");
        movie15.setTicketPrice(550.0);
        movie15.setStatus(MovieStatus.NOW_SHOWING);
        movie15.setPosterUrl("https://image.tmdb.org/t/p/w500/oYuLEt3zVCKq57quZFyefz5oBrh.jpg"); // Начало
        movie15.setTrailerUrl("https://www.youtube.com/embed/YoHD9XEInc0");
        movieRepository.save(movie15);
        createShowtimes(movie15);
        
        // Фильм 16: Один дома
        Movie movie16 = new Movie();
        movie16.setTitle("Один дома");
        movie16.setDescription("8-летний Кевин случайно остается один дома во время рождественских каникул и должен защищать свой дом от грабителей.");
        movie16.setGenre("Комедия");
        movie16.setDuration(103);
        movie16.setDirector("Крис Коламбус");
        movie16.setCast("Маколей Калкин, Джо Пеши, Дэниел Стерн, Кэтрин О'Хара");
        movie16.setReleaseYear(1990);
        movie16.setRating("PG");
        movie16.setTicketPrice(450.0);
        movie16.setStatus(MovieStatus.NOW_SHOWING);
        movie16.setPosterUrl("https://image.tmdb.org/t/p/w500/9wSbe4nwz93FIJxl0hDLSiStMa3.jpg"); // Один дома
        movie16.setTrailerUrl("https://www.youtube.com/embed/jEDaVHmw7r4");
        movieRepository.save(movie16);
        createShowtimes(movie16);
        
        // Фильм 17: Сияние
        Movie movie17 = new Movie();
        movie17.setTitle("Сияние");
        movie17.setDescription("Писатель берет работу смотрителя отеля на зиму, где он и его семья становятся пленниками сверхъестественных сил.");
        movie17.setGenre("Ужасы");
        movie17.setDuration(146);
        movie17.setDirector("Стэнли Кубрик");
        movie17.setCast("Джек Николсон, Шелли Дюваль, Дэнни Ллойд");
        movie17.setReleaseYear(1980);
        movie17.setRating("R");
        movie17.setTicketPrice(500.0);
        movie17.setStatus(MovieStatus.NOW_SHOWING);
        movie17.setPosterUrl("https://image.tmdb.org/t/p/w500/9n2pIFphuHsCYo7z3WzMcbkB4kH.jpg"); // Сияние
        movie17.setTrailerUrl("https://www.youtube.com/embed/S014oGZiSdI");
        movieRepository.save(movie17);
        createShowtimes(movie17);
        
        // Фильм 18: Форрест Гамп
        Movie movie18 = new Movie();
        movie18.setTitle("Форрест Гамп");
        movie18.setDescription("История жизни Форреста Гампа, медлительного, но добросердечного человека из Алабамы, который случайно стал свидетелем многих исторических событий.");
        movie18.setGenre("Драма");
        movie18.setDuration(142);
        movie18.setDirector("Роберт Земекис");
        movie18.setCast("Том Хэнкс, Робин Райт, Гэри Синиз, Салли Филд");
        movie18.setReleaseYear(1994);
        movie18.setRating("PG-13");
        movie18.setTicketPrice(550.0);
        movie18.setStatus(MovieStatus.NOW_SHOWING);
        movie18.setPosterUrl("https://image.tmdb.org/t/p/w500/arw2vcBveWHOVbWAUMHBXMg0p46.jpg"); // Форрест Гамп
        movie18.setTrailerUrl("https://www.youtube.com/embed/bLvqoHBptjg");
        movieRepository.save(movie18);
        createShowtimes(movie18);
        
        // Фильм 19: Мстители: Война бесконечности
        Movie movie19 = new Movie();
        movie19.setTitle("Мстители: Война бесконечности");
        movie19.setDescription("Мстители и их союзники должны быть готовы пожертвовать всем в попытке победить могущественного Таноса.");
        movie19.setGenre("Супергерой");
        movie19.setDuration(149);
        movie19.setDirector("Энтони Руссо, Джо Руссо");
        movie19.setCast("Роберт Дауни мл., Крис Хемсворт, Марк Руффало, Крис Эванс");
        movie19.setReleaseYear(2018);
        movie19.setRating("PG-13");
        movie19.setTicketPrice(680.0);
        movie19.setStatus(MovieStatus.COMING_SOON);
        movie19.setPosterUrl("https://image.tmdb.org/t/p/w500/7WsyChQLEftFiDOVTGkv3hFpyyt.jpg"); // Мстители: Война бесконечности
        movie19.setTrailerUrl("https://www.youtube.com/embed/6ZfuNTqbHE8");
        movieRepository.save(movie19);
        
        // Фильм 20: Паразиты
        Movie movie20 = new Movie();
        movie20.setTitle("Паразиты");
        movie20.setDescription("Все члены семьи Ки получают прибыльную работу благодаря притворству, но они не готовы к неожиданной встрече.");
        movie20.setGenre("Драма");
        movie20.setDuration(132);
        movie20.setDirector("Пон Джун-хо");
        movie20.setCast("Сон Кан-хо, Ли Сон-гюн, Чо Ё Чон, Чхве У-сик");
        movie20.setReleaseYear(2019);
        movie20.setRating("R");
        movie20.setTicketPrice(600.0);
        movie20.setStatus(MovieStatus.NOW_SHOWING);
        movie20.setPosterUrl("https://image.tmdb.org/t/p/w500/7IiTTgloJzvGI1TAYymCfbfl3vT.jpg"); // Паразиты
        movie20.setTrailerUrl("https://www.youtube.com/embed/5xH0HfJHsaY");
        movieRepository.save(movie20);
        createShowtimes(movie20);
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




