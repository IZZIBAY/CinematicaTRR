package com.cinetamica.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.cinetamica.model.Booking;
import com.cinetamica.model.Ticket;
import com.cinetamica.model.User;
import com.cinetamica.repository.UserRepository;
import com.cinetamica.service.BookingService;
import com.cinetamica.service.PdfExportService;

@Controller
@RequestMapping("/booking")
public class BookingController {
    
    @Autowired
    private BookingService bookingService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PdfExportService pdfExportService;
    
    @GetMapping("/seats/{showtimeId}")
    public String selectSeats(@PathVariable Long showtimeId, 
                             @RequestParam(defaultValue = "purchase") String mode,
                             Model model) {
        // Получаем информацию о сеансе
        com.cinetamica.model.Showtime showtime = bookingService.getShowtimeById(showtimeId);
        if (showtime == null) {
            return "redirect:/movies?error=Сеанс не найден";
        }
        
        // Получаем занятые места (брони и билеты)
        Map<String, String> occupiedSeats = bookingService.getOccupiedSeats(showtimeId);
        
        model.addAttribute("showtimeId", showtimeId);
        model.addAttribute("mode", mode);
        model.addAttribute("showtime", showtime);
        model.addAttribute("occupiedSeats", occupiedSeats);
        return "booking/seats";
    }
    
    @GetMapping("/history")
    public String bookingHistory(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();
        
        List<Booking> bookings = bookingService.getUserBookings(user.getId());
        List<Ticket> tickets = bookingService.getUserTickets(user.getId());
        
        model.addAttribute("bookings", bookings);
        model.addAttribute("tickets", tickets);
        return "booking/history";
    }
    
    @PostMapping("/create")
    @ResponseBody
    public Map<String, Object> createBooking(@RequestBody Map<String, Object> bookingData) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            
            if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser")) {
                response.put("success", false);
                response.put("message", "Необходимо войти в систему");
                return response;
            }
            
            User user = (User) auth.getPrincipal();
            
            // Проверка на null для showtimeId
            Object showtimeIdObj = bookingData.get("showtimeId");
            if (showtimeIdObj == null) {
                response.put("success", false);
                response.put("message", "Не указан ID сеанса");
                return response;
            }
            Long showtimeId = Long.parseLong(showtimeIdObj.toString());
            
            // Проверка на null для seats
            @SuppressWarnings("unchecked")
            List<String> seats = (List<String>) bookingData.get("seats");
            if (seats == null || seats.isEmpty()) {
                response.put("success", false);
                response.put("message", "Не выбраны места");
                return response;
            }
            
            // Проверка на null для mode
            Object modeObj = bookingData.get("mode");
            if (modeObj == null) {
                response.put("success", false);
                response.put("message", "Не указан режим (purchase/booking)");
                return response;
            }
            String mode = modeObj.toString();
            
            if ("purchase".equals(mode)) {
                // Прямая покупка билетов
                bookingService.purchaseTicketsDirectly(user, showtimeId, seats);
                
                // Обновляем пользователя в сессии
                updateUserInSession(user.getId());
                
                response.put("success", true);
                response.put("message", "Билеты успешно куплены!");
                response.put("redirect", "/booking/history?purchase=true");
            } else {
                // Бронирование
                List<Long> bookingIds = new ArrayList<>();
                for (String seat : seats) {
                    String row = seat.substring(0, 1);
                    int seatNum = Integer.parseInt(seat.substring(1));
                    
                    Booking booking = bookingService.createBooking(user, showtimeId, seatNum, row.charAt(0) - 'A' + 1);
                    bookingIds.add(booking.getId());
                }
                
                response.put("success", true);
                response.put("message", "Места успешно забронированы!");
                response.put("bookingIds", bookingIds);
                response.put("redirect", "/booking/history?success=true");
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        
        return response;
    }
    
    private void updateUserInSession(Long userId) {
        User updatedUser = userRepository.findById(userId).orElse(null);
        if (updatedUser != null) {
            Authentication newAuth = new UsernamePasswordAuthenticationToken(
                updatedUser, 
                updatedUser.getPassword(), 
                updatedUser.getAuthorities()
            );
            SecurityContextHolder.getContext().setAuthentication(newAuth);
        }
    }
    
    @PostMapping("/cancel/{id}")
    public String cancelBooking(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();
        
        try {
            bookingService.cancelBooking(id, user);
            return "redirect:/booking/history?cancelled=true";
        } catch (Exception e) {
            return "redirect:/booking/history?error=" + e.getMessage();
        }
    }
    
    @PostMapping("/purchase/{bookingId}")
    public String purchaseTicket(@PathVariable Long bookingId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();
        
        try {
            bookingService.purchaseTicket(user, bookingId);
            
            // Обновляем пользователя в сессии
            updateUserInSession(user.getId());
            
            return "redirect:/booking/history?purchase=true";
        } catch (Exception e) {
            return "redirect:/booking/history?error=" + e.getMessage();
        }
    }
    
    @GetMapping("/ticket/{ticketId}/pdf")
    public ResponseEntity<byte[]> downloadTicketPdf(@PathVariable Long ticketId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();
        
        List<Ticket> userTickets = bookingService.getUserTickets(user.getId());
        Ticket ticket = userTickets.stream()
                .filter(t -> t.getId().equals(ticketId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Билет не найден"));
        
        byte[] pdfBytes = pdfExportService.generateTicketPdf(ticket);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "ticket-" + ticketId + ".pdf");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }
    
    @PostMapping("/cancel-ticket/{ticketId}")
    public String cancelTicket(@PathVariable Long ticketId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) auth.getPrincipal();
        
        try {
            bookingService.cancelTicket(ticketId, user);
            return "redirect:/booking/history?cancelled=true";
        } catch (Exception e) {
            return "redirect:/booking/history?error=" + e.getMessage();
        }
    }
}

