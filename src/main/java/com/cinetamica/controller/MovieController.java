package com.cinetamica.controller;

import com.cinetamica.model.Movie;
import com.cinetamica.model.User;
import com.cinetamica.service.FavoriteService;
import com.cinetamica.service.MovieService;
import com.cinetamica.service.ReviewService;
import com.cinetamica.repository.ShowtimeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class MovieController {
    
    @Autowired
    private MovieService movieService;
    
    @Autowired
    private FavoriteService favoriteService;
    
    @Autowired
    private ReviewService reviewService;
    
    @Autowired
    private ShowtimeRepository showtimeRepository;
    
    @GetMapping("/")
    public String homePage(Model model, 
                          @RequestParam(defaultValue = "1") int nowShowingPage,
                          @RequestParam(defaultValue = "1") int comingSoonPage) {
        List<Movie> allNowShowing = movieService.getNowShowingMovies();
        List<Movie> allComingSoon = movieService.getComingSoonMovies();
        
        // Пагинация: 6 фильмов на страницу
        int pageSize = 6;
        
        // Для "Сейчас в прокате"
        int nowShowingStart = (nowShowingPage - 1) * pageSize;
        int nowShowingEnd = Math.min(nowShowingStart + pageSize, allNowShowing.size());
        List<Movie> nowShowing = allNowShowing.subList(
            Math.min(nowShowingStart, allNowShowing.size()), 
            nowShowingEnd
        );
        int nowShowingTotalPages = (int) Math.ceil((double) allNowShowing.size() / pageSize);
        
        // Для "Скоро в прокате"
        int comingSoonStart = (comingSoonPage - 1) * pageSize;
        int comingSoonEnd = Math.min(comingSoonStart + pageSize, allComingSoon.size());
        List<Movie> comingSoon = allComingSoon.subList(
            Math.min(comingSoonStart, allComingSoon.size()), 
            comingSoonEnd
        );
        int comingSoonTotalPages = (int) Math.ceil((double) allComingSoon.size() / pageSize);
        
        // Получаем текущего пользователя для проверки избранного
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = null;
        Map<Long, Boolean> favoriteMap = new HashMap<>();
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            currentUser = (User) auth.getPrincipal();
            // Создаем карту избранного для всех фильмов
            for (Movie movie : nowShowing) {
                favoriteMap.put(movie.getId(), favoriteService.isFavorite(currentUser, movie));
            }
            for (Movie movie : comingSoon) {
                favoriteMap.put(movie.getId(), favoriteService.isFavorite(currentUser, movie));
            }
        }
        
        model.addAttribute("nowShowing", nowShowing);
        model.addAttribute("comingSoon", comingSoon);
        model.addAttribute("nowShowingPage", nowShowingPage);
        model.addAttribute("nowShowingTotalPages", nowShowingTotalPages);
        model.addAttribute("comingSoonPage", comingSoonPage);
        model.addAttribute("comingSoonTotalPages", comingSoonTotalPages);
        model.addAttribute("favoriteMap", favoriteMap);
        model.addAttribute("currentUser", currentUser);
        
        return "index";
    }
    
    @GetMapping("/movies")
    public String moviesPage(Model model, 
                           @RequestParam(required = false) String genre, 
                           @RequestParam(required = false) String status,
                           @RequestParam(required = false) String search,
                           @RequestParam(required = false) Integer year,
                           @RequestParam(required = false, defaultValue = "title") String sortBy,
                           @RequestParam(required = false, defaultValue = "asc") String sortOrder,
                           @RequestParam(defaultValue = "1") int page) {
        try {
            List<Movie> allMovies;
            
            // Расширенный поиск
            if (search != null && !search.trim().isEmpty()) {
                allMovies = movieService.searchMovies(search.trim());
            } else if ((genre != null && !genre.trim().isEmpty()) || 
                      (status != null && !status.trim().isEmpty()) || 
                      year != null) {
                allMovies = movieService.findByFilters(
                    genre != null ? genre.trim() : null, 
                    status != null ? status.trim() : null, 
                    year
                );
            } else {
                allMovies = movieService.getAllMovies();
            }
            
            // Сортировка
            Comparator<Movie> comparator = getComparator(sortBy);
            if ("desc".equalsIgnoreCase(sortOrder)) {
                comparator = comparator.reversed();
            }
            allMovies = allMovies.stream()
                    .sorted(comparator)
                    .collect(Collectors.toList());
            
            // Пагинация: 9 фильмов на страницу
            int pageSize = 9;
            int totalPages = allMovies.isEmpty() ? 1 : (int) Math.ceil((double) allMovies.size() / pageSize);
            
            // Проверка валидности страницы
            if (page < 1) page = 1;
            if (totalPages > 0 && page > totalPages) page = totalPages;
            
            int start = (page - 1) * pageSize;
            int end = Math.min(start + pageSize, allMovies.size());
            List<Movie> movies;
            if (allMovies.isEmpty()) {
                movies = allMovies;
            } else {
                movies = allMovies.subList(
                    Math.min(start, allMovies.size()), 
                    end
                );
            }
            
            // Получаем текущего пользователя для проверки избранного
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = null;
            Map<Long, Boolean> favoriteMap = new HashMap<>();
            if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
                try {
                    currentUser = (User) auth.getPrincipal();
                    // Создаем карту избранного для быстрого доступа
                    for (Movie movie : movies) {
                        favoriteMap.put(movie.getId(), favoriteService.isFavorite(currentUser, movie));
                    }
                } catch (Exception e) {
                    // Если ошибка с пользователем, продолжаем без избранного
                    System.err.println("Ошибка при получении избранного: " + e.getMessage());
                }
            }
            
            model.addAttribute("movies", movies);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", totalPages);
            model.addAttribute("selectedGenre", genre);
            model.addAttribute("selectedStatus", status);
            model.addAttribute("search", search);
            model.addAttribute("year", year);
            model.addAttribute("sortBy", sortBy);
            model.addAttribute("sortOrder", sortOrder);
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("favoriteMap", favoriteMap);
            
            return "movies/list";
        } catch (Exception e) {
            // Логируем ошибку для отладки
            System.err.println("Ошибка при загрузке страницы фильмов: " + e.getMessage());
            e.printStackTrace();
            // Возвращаем пустую страницу с сообщением об ошибке
            model.addAttribute("movies", List.of());
            model.addAttribute("currentPage", 1);
            model.addAttribute("totalPages", 1);
            model.addAttribute("error", "Произошла ошибка при загрузке фильмов. Пожалуйста, попробуйте позже.");
            return "movies/list";
        }
    }
    
    private Comparator<Movie> getComparator(String sortBy) {
        return switch (sortBy.toLowerCase()) {
            case "rating" -> Comparator.comparing(Movie::getAverageRating);
            case "year" -> Comparator.comparing(Movie::getReleaseYear);
            case "price" -> Comparator.comparing(Movie::getTicketPrice);
            case "reviews" -> Comparator.comparing(Movie::getReviewCount);
            default -> Comparator.comparing(Movie::getTitle);
        };
    }
    
    @GetMapping("/movies/{id}")
    public String movieDetails(@PathVariable Long id, Model model) {
        Movie movie = movieService.findById(id)
                .orElseThrow(() -> new RuntimeException("Фильм не найден"));
        
        // Получаем текущего пользователя
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = null;
        boolean isFavorite = false;
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            currentUser = (User) auth.getPrincipal();
            isFavorite = favoriteService.isFavorite(currentUser, movie);
        }
        
        // Получаем похожие фильмы
        List<Movie> similarMovies = movieService.findByGenre(movie.getGenre())
                .stream()
                .filter(m -> !m.getId().equals(id))
                .limit(3)
                .toList();
        
        // Загружаем сеансы отдельно, чтобы избежать LazyInitializationException
        var showtimes = showtimeRepository.findByMovieId(id);
        
        // Получаем отзывы
        var reviews = reviewService.getMovieReviews(movie);
        // Инициализируем ленивые связи для шаблона
        if (reviews != null) {
            for (var review : reviews) {
                try {
                    if (review != null && review.getUser() != null) {
                        review.getUser().getUsername();
                    }
                } catch (Exception ignored) {}
            }
        }
        
        model.addAttribute("movie", movie);
        model.addAttribute("similarMovies", similarMovies);
        model.addAttribute("showtimes", showtimes);
        model.addAttribute("isFavorite", isFavorite);
        model.addAttribute("reviews", reviews);
        model.addAttribute("currentUser", currentUser);
        
        return "movies/details";
    }
    
    @GetMapping("/movies/search")
    public String searchMovies(@RequestParam String query, Model model) {
        List<Movie> movies = movieService.searchByTitle(query);
        model.addAttribute("movies", movies);
        model.addAttribute("query", query);
        return "movies/search";
    }
}

