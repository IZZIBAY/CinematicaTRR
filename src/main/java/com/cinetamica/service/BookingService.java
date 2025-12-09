package com.cinetamica.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cinetamica.model.Booking;
import com.cinetamica.model.BookingStatus;
import com.cinetamica.model.Movie;
import com.cinetamica.model.Showtime;
import com.cinetamica.model.Ticket;
import com.cinetamica.model.TicketStatus;
import com.cinetamica.model.User;
import com.cinetamica.repository.BookingRepository;
import com.cinetamica.repository.ShowtimeRepository;
import com.cinetamica.repository.TicketRepository;
import com.cinetamica.repository.UserRepository;

@Service
@Transactional
public class BookingService {
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private ShowtimeRepository showtimeRepository;
    
    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public Booking createBooking(User user, Long showtimeId, Integer seatNumber, Integer rowNumber) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new RuntimeException("Сеанс не найден"));
        
        // Проверяем доступность места
        if (!isSeatAvailable(showtimeId, seatNumber, rowNumber)) {
            throw new RuntimeException("Место уже занято");
        }
        
        Booking booking = new Booking(user, showtime, seatNumber, rowNumber);
        return bookingRepository.save(booking);
    }
    
    public void cancelBooking(Long bookingId, User user) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Бронирование не найдено"));
        
        if (!booking.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Это не ваше бронирование");
        }
        
        // Проверяем, что бронь еще активна
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new RuntimeException("Бронь уже отменена или истекла");
        }
        
        // Отменяем бронь (деньги не списывались, поэтому возвращать нечего)
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }
    
    public Ticket purchaseTicket(User user, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Бронь не найдена"));
        
        if (!booking.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Недостаточно прав для покупки билета");
        }
        
        // Получаем цену билета из фильма
        Movie movie = booking.getShowtime().getMovie();
        Double basePrice = movie.getTicketPrice();
        if (basePrice == null) {
            basePrice = 500.0; // Цена по умолчанию
        }
        
        // Определяем цену билета (VIP или обычный)
        Double ticketPrice = basePrice;
        if (booking.getRowNumber() <= 2) { // Ряды A и B (1 и 2) - VIP
            ticketPrice = basePrice * 1.5; // VIP места дороже на 50%
        }
        
        // Проверяем баланс
        if (user.getBalance() < ticketPrice) {
            throw new RuntimeException("Недостаточно средств на балансе! У вас: " + user.getBalance() + " сом, нужно: " + ticketPrice + " сом");
        }
        
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new RuntimeException("Бронь не активна");
        }
        
        if (booking.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Бронь истекла");
        }
        
        // Списываем деньги
        user.deductBalance(ticketPrice);
        userRepository.save(user); // Сохраняем обновленный баланс
        
        // Создаем билет
        Ticket ticket = new Ticket(user, booking.getShowtime(), 
                booking.getSeatNumber(), booking.getRowNumber(), ticketPrice);
        ticket.setPurchaseDate(LocalDateTime.now());
        ticket.setPrice(ticketPrice);
        
        // Обновляем статус брони
        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);
        
        return ticketRepository.save(ticket);
    }
    
    public boolean isSeatAvailable(Long showtimeId, Integer seatNumber, Integer rowNumber) {
        // Проверяем активные брони
        List<Booking> activeBookings = bookingRepository.findByShowtimeId(showtimeId);
        for (Booking booking : activeBookings) {
            if (booking.getSeatNumber().equals(seatNumber) && 
                booking.getRowNumber().equals(rowNumber) && 
                booking.getStatus() == BookingStatus.PENDING &&
                booking.getExpiryDate().isAfter(LocalDateTime.now())) {
                return false;
            }
        }
        
        // Проверяем купленные билеты
        List<Ticket> tickets = ticketRepository.findByShowtimeId(showtimeId);
        for (Ticket ticket : tickets) {
            if (ticket.getSeatNumber().equals(seatNumber) && 
                ticket.getRowNumber().equals(rowNumber) && 
                ticket.getStatus() == TicketStatus.ACTIVE) {
                return false;
            }
        }
        
        return true;
    }
    
    public List<Booking> getUserBookings(Long userId) {
        return bookingRepository.findByUserId(userId);
    }
    
    public List<Ticket> getUserTickets(Long userId) {
        return ticketRepository.findByUserId(userId);
    }
    
    public List<Ticket> purchaseTicketsDirectly(User user, Long showtimeId, List<String> seats) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new RuntimeException("Сеанс не найден"));
        
        // Получаем цену билета из фильма
        Movie movie = showtime.getMovie();
        Double basePrice = movie.getTicketPrice();
        if (basePrice == null) {
            basePrice = 500.0; // Цена по умолчанию
        }
        
        List<Ticket> tickets = new ArrayList<>();
        double totalPrice = 0.0;
        
        // Проверяем доступность всех мест и считаем общую стоимость
        for (String seat : seats) {
            String row = seat.substring(0, 1);
            int seatNum = Integer.parseInt(seat.substring(1));
            int rowNum = row.charAt(0) - 'A' + 1;
            
            if (!isSeatAvailable(showtimeId, seatNum, rowNum)) {
                throw new RuntimeException("Место " + seat + " уже занято");
            }
            
            // Определяем цену (VIP или обычное)
            double price = (rowNum <= 2) ? basePrice * 1.5 : basePrice;
            totalPrice += price;
        }
        
        // Проверяем баланс
        if (user.getBalance() < totalPrice) {
            throw new RuntimeException("Недостаточно средств! У вас: " + user.getBalance() + " сом, нужно: " + totalPrice + " сом");
        }
        
        // Списываем деньги
        user.deductBalance(totalPrice);
        userRepository.save(user);
        
        // Создаем билеты
        for (String seat : seats) {
            String row = seat.substring(0, 1);
            int seatNum = Integer.parseInt(seat.substring(1));
            int rowNum = row.charAt(0) - 'A' + 1;
            double price = (rowNum <= 2) ? basePrice * 1.5 : basePrice;
            
            Ticket ticket = new Ticket(user, showtime, seatNum, rowNum, price);
            ticket.setPurchaseDate(LocalDateTime.now());
            ticket.setPrice(price);
            tickets.add(ticketRepository.save(ticket));
        }
        
        return tickets;
    }
    
    public void cancelTicket(Long ticketId, User currentUser) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Билет не найден"));
        
        // Только админ может отменять билеты
        boolean isAdmin = currentUser.getRole() == com.cinetamica.model.Role.ADMIN;
        
        if (!isAdmin) {
            throw new RuntimeException("Недостаточно прав для отмены билета. Только администратор может отменить билет.");
        }
        
        // Проверяем, что билет еще активен
        if (ticket.getStatus() != TicketStatus.ACTIVE) {
            throw new RuntimeException("Билет уже отменен или использован");
        }
        
        // Возвращаем деньги на баланс пользователя (владельца билета)
        User ticketOwner = ticket.getUser();
        ticketOwner.addBalance(ticket.getPrice());
        userRepository.save(ticketOwner);
        
        // Отменяем билет
        ticket.setStatus(TicketStatus.CANCELLED);
        ticketRepository.save(ticket);
    }
    
    public List<Booking> getExpiredBookings() {
        return bookingRepository.findByExpiryDateBefore(LocalDateTime.now());
    }
    
    public void cleanupExpiredBookings() {
        List<Booking> expiredBookings = getExpiredBookings();
        int cleanedCount = 0;
        for (Booking booking : expiredBookings) {
            if (booking.getStatus() == BookingStatus.PENDING) {
                booking.setStatus(BookingStatus.EXPIRED);
                bookingRepository.save(booking);
                cleanedCount++;
            }
        }
        if (cleanedCount > 0) {
            System.out.println("Очищено истекших броней: " + cleanedCount);
        }
    }
    
    // Улучшенная проверка доступности места с учетом истекших броней
    public boolean isSeatAvailableImproved(Long showtimeId, Integer seatNumber, Integer rowNumber) {
        // Проверяем активные брони (только PENDING и не истекшие)
        List<Booking> activeBookings = bookingRepository.findByShowtimeId(showtimeId);
        for (Booking booking : activeBookings) {
            if (booking.getSeatNumber().equals(seatNumber) && 
                booking.getRowNumber().equals(rowNumber)) {
                // Бронь занята, если она PENDING и не истекла
                if (booking.getStatus() == BookingStatus.PENDING && 
                    booking.getExpiryDate() != null &&
                    booking.getExpiryDate().isAfter(LocalDateTime.now())) {
                    return false;
                }
                // Игнорируем истекшие, отмененные и подтвержденные брони
            }
        }
        
        // Проверяем купленные билеты
        List<Ticket> tickets = ticketRepository.findByShowtimeId(showtimeId);
        for (Ticket ticket : tickets) {
            if (ticket.getSeatNumber().equals(seatNumber) && 
                ticket.getRowNumber().equals(rowNumber) && 
                ticket.getStatus() == TicketStatus.ACTIVE) {
                return false;
            }
        }
        
        return true;
    }
    
    // Получить информацию о сеансе
    public Showtime getShowtimeById(Long showtimeId) {
        return showtimeRepository.findById(showtimeId).orElse(null);
    }
    
    // Получить карту занятых мест для сеанса
    public Map<String, String> getOccupiedSeats(Long showtimeId) {
        Map<String, String> occupiedSeats = new HashMap<>();
        
        // Получаем активные брони
        List<Booking> bookings = bookingRepository.findByShowtimeId(showtimeId);
        for (Booking booking : bookings) {
            if (booking.getStatus() == BookingStatus.PENDING && 
                booking.getExpiryDate() != null &&
                booking.getExpiryDate().isAfter(LocalDateTime.now())) {
                String rowLetter = String.valueOf((char) ('A' + booking.getRowNumber() - 1));
                String seatKey = rowLetter + booking.getSeatNumber();
                occupiedSeats.put(seatKey, "booking");
            }
        }
        
        // Получаем купленные билеты
        List<Ticket> tickets = ticketRepository.findByShowtimeId(showtimeId);
        for (Ticket ticket : tickets) {
            if (ticket.getStatus() == TicketStatus.ACTIVE) {
                String rowLetter = String.valueOf((char) ('A' + ticket.getRowNumber() - 1));
                String seatKey = rowLetter + ticket.getSeatNumber();
                occupiedSeats.put(seatKey, "ticket");
            }
        }
        
        return occupiedSeats;
    }
}

