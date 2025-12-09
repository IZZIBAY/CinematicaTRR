package com.cinetamica.config;

import com.cinetamica.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledTasks {
    
    @Autowired
    private BookingService bookingService;
    
    // Очистка истекших броней каждые 5 минут
    @Scheduled(fixedRate = 300000) // 300000 миллисекунд = 5 минут
    public void cleanupExpiredBookings() {
        try {
            bookingService.cleanupExpiredBookings();
            System.out.println("✅ Очистка истекших броней выполнена: " + java.time.LocalDateTime.now());
        } catch (Exception e) {
            System.err.println("❌ Ошибка при очистке истекших броней: " + e.getMessage());
        }
    }
}










