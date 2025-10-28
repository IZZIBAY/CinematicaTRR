package com.cinetamica.service;

import com.cinetamica.model.*;
import com.cinetamica.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
        
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }
    
    public Ticket purchaseTicket(User user, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Бронь не найдена"));
        
        if (!booking.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Недостаточно прав для покупки билета");
        }
        
        // Определяем цену билета (VIP или обычный)
        Double ticketPrice = 500.0;
        if (booking.getRowNumber() <= 2) { // Ряды A и B (1 и 2) - VIP
            ticketPrice = 750.0;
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
    
    public void cancelBooking(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Бронь не найдена"));
        
        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("Недостаточно прав для отмены брони");
        }
        
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }
    
    public List<Ticket> purchaseTicketsDirectly(User user, Long showtimeId, List<String> seats) {
        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new RuntimeException("Сеанс не найден"));
        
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
            double price = (rowNum <= 2) ? 750.0 : 500.0;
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
            double price = (rowNum <= 2) ? 750.0 : 500.0;
            
            Ticket ticket = new Ticket(user, showtime, seatNum, rowNum, price);
            ticket.setPurchaseDate(LocalDateTime.now());
            ticket.setPrice(price);
            tickets.add(ticketRepository.save(ticket));
        }
        
        return tickets;
    }
    
    public void cancelTicket(Long ticketId, Long userId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Билет не найден"));
        
        if (!ticket.getUser().getId().equals(userId)) {
            throw new RuntimeException("Недостаточно прав для отмены билета");
        }
        
        ticket.setStatus(TicketStatus.CANCELLED);
        ticketRepository.save(ticket);
    }
    
    public List<Booking> getExpiredBookings() {
        return bookingRepository.findByExpiryDateBefore(LocalDateTime.now());
    }
    
    public void cleanupExpiredBookings() {
        List<Booking> expiredBookings = getExpiredBookings();
        for (Booking booking : expiredBookings) {
            if (booking.getStatus() == BookingStatus.PENDING) {
                booking.setStatus(BookingStatus.EXPIRED);
                bookingRepository.save(booking);
            }
        }
    }
}

