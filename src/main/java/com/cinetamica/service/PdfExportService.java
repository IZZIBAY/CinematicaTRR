package com.cinetamica.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Service;

import com.cinetamica.model.Ticket;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;

@Service
public class PdfExportService {
    
    public byte[] generateTicketPdf(Ticket ticket) {
        try {
            String html = generateTicketHtml(ticket);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            
            ConverterProperties properties = new ConverterProperties();
            HtmlConverter.convertToPdf(html, outputStream, properties);
            
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Ошибка генерации PDF билета", e);
        }
    }
    
    private String generateTicketHtml(Ticket ticket) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        String qrCodeBase64 = generateQRCodeBase64(ticket);
        String ticketCode = String.format("TICKET-%06d", ticket.getId());
        String rowLetter = String.valueOf((char) ('A' + ticket.getRowNumber() - 1));
        
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    @page {
                        size: A6;
                        margin: 10mm;
                    }
                    body {
                        font-family: Arial, sans-serif;
                        background: #0a0e27;
                        padding: 0;
                        margin: 0;
                        color: #e6e9ff;
                    }
                    .ticket {
                        background: #1a1a2e;
                        border: 3px solid #667eea;
                        border-radius: 12px;
                        overflow: hidden;
                        width: 100%%;
                    }
                    .ticket-header {
                        background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
                        padding: 20px;
                        color: white;
                        text-align: center;
                    }
                    .logo {
                        font-size: 24px;
                        font-weight: bold;
                        margin-bottom: 5px;
                        letter-spacing: 2px;
                    }
                    .ticket-number {
                        font-size: 11px;
                        opacity: 0.9;
                        margin-bottom: 5px;
                    }
                    .header-title {
                        font-size: 14px;
                        opacity: 0.95;
                    }
                    .ticket-body {
                        padding: 25px;
                    }
                    .movie-title {
                        font-size: 22px;
                        font-weight: bold;
                        color: #7ea6ff;
                        margin-bottom: 15px;
                        text-align: center;
                        line-height: 1.3;
                    }
                    .info-row {
                        margin-bottom: 15px;
                    }
                    .info-item {
                        display: table;
                        width: 100%%;
                        margin-bottom: 10px;
                    }
                    .info-label {
                        display: table-cell;
                        font-size: 11px;
                        text-transform: uppercase;
                        color: #9fa6c8;
                        letter-spacing: 1px;
                        width: 30%%;
                        vertical-align: middle;
                    }
                    .info-value {
                        display: table-cell;
                        font-size: 16px;
                        font-weight: bold;
                        color: #e6e9ff;
                        vertical-align: middle;
                    }
                    .seat-info {
                        display: table;
                        width: 100%%;
                        margin: 20px 0;
                    }
                    .seat-box {
                        display: table-cell;
                        width: 50%%;
                        padding: 15px;
                        background: rgba(124, 243, 255, 0.1);
                        border-radius: 8px;
                        border-left: 4px solid #7ea6ff;
                        text-align: center;
                        vertical-align: middle;
                    }
                    .seat-box:first-child {
                        padding-right: 10px;
                    }
                    .seat-box:last-child {
                        padding-left: 10px;
                    }
                    .seat-label {
                        font-size: 10px;
                        text-transform: uppercase;
                        color: #9fa6c8;
                        letter-spacing: 1px;
                        margin-bottom: 5px;
                    }
                    .seat-value {
                        font-size: 24px;
                        font-weight: bold;
                        color: #7ea6ff;
                    }
                    .price-box {
                        background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
                        color: white;
                        padding: 18px;
                        border-radius: 10px;
                        text-align: center;
                        margin: 20px 0;
                    }
                    .price-label {
                        font-size: 10px;
                        text-transform: uppercase;
                        opacity: 0.9;
                        letter-spacing: 1px;
                        margin-bottom: 5px;
                    }
                    .price-value {
                        font-size: 26px;
                        font-weight: bold;
                    }
                    .qr-section {
                        text-align: center;
                        margin: 25px 0;
                        padding: 20px;
                        background: rgba(102, 126, 234, 0.1);
                        border-radius: 10px;
                    }
                    .qr-label {
                        font-size: 12px;
                        color: #7ea6ff;
                        font-weight: 600;
                        margin-bottom: 12px;
                    }
                    .qr-code {
                        width: 150px;
                        height: 150px;
                        background: white;
                        padding: 10px;
                        border-radius: 10px;
                        box-shadow: 0 3px 12px rgba(0, 0, 0, 0.3);
                        margin: 0 auto 12px;
                        display: inline-block;
                    }
                    .qr-code img {
                        width: 100%%;
                        height: 100%%;
                        display: block;
                    }
                    .ticket-code-display {
                        font-family: 'Courier New', monospace;
                        font-size: 10px;
                        color: #e6e9ff;
                        background: rgba(102, 126, 234, 0.2);
                        padding: 5px 10px;
                        border-radius: 6px;
                        letter-spacing: 1px;
                        display: inline-block;
                    }
                    .ticket-footer {
                        padding: 15px 25px;
                        background: rgba(7, 9, 21, 0.5);
                        border-top: 2px solid rgba(124, 243, 255, 0.2);
                        text-align: center;
                    }
                    .footer-text {
                        font-size: 10px;
                        color: #9fa6c8;
                        margin: 3px 0;
                    }
                    .icon {
                        display: inline;
                        margin-right: 5px;
                        color: #7ea6ff;
                    }
                </style>
            </head>
            <body>
                <div class="ticket">
                    <div class="ticket-header">
                        <div class="logo">Cinematica TRIO</div>
                        <div class="ticket-number">%s</div>
                        <div class="header-title">Билет на сеанс</div>
                    </div>
                    
                    <div class="ticket-body">
                        <div class="movie-title">%s</div>
                        
                        <div class="info-row">
                            <div class="info-item">
                                <div class="info-label">📅 Дата и время</div>
                                <div class="info-value">%s</div>
                            </div>
                            <div class="info-item">
                                <div class="info-label">🎭 Зал</div>
                                <div class="info-value">№ %d</div>
                            </div>
                        </div>
                        
                        <div class="seat-info">
                            <div class="seat-box">
                                <div class="seat-label">Ряд</div>
                                <div class="seat-value">%s</div>
                            </div>
                            <div class="seat-box">
                                <div class="seat-label">Место</div>
                                <div class="seat-value">%d</div>
                            </div>
                        </div>
                        
                        <div class="price-box">
                            <div class="price-label">Цена билета</div>
                            <div class="price-value">%.0f сом</div>
                        </div>
                        
                        <div class="qr-section">
                            <div class="qr-label">QR-код для входа</div>
                            <div class="qr-code">
                                <img src="data:image/png;base64,%s" alt="QR Code">
                            </div>
                            <div class="ticket-code-display">%s</div>
                        </div>
                    </div>
                    
                    <div class="ticket-footer">
                        <div class="footer-text">
                            🍿 Приятного просмотра! 🎬
                        </div>
                        <div class="footer-text">Предъявите QR-код при входе в кинозал</div>
                        <div class="footer-text" style="margin-top: 8px; color: #999;">
                            Cinematica TRIO © 2024 | Ваш домашний кинотеатр
                        </div>
                    </div>
                </div>
            </body>
            </html>
            """,
            ticketCode,
            ticket.getShowtime().getMovie().getTitle(),
            ticket.getShowtime().getStartTime().format(formatter),
            ticket.getShowtime().getHallNumber(),
            rowLetter,
            ticket.getSeatNumber(),
            ticket.getPrice(),
            qrCodeBase64,
            ticketCode
        );
    }
    
    private String generateQRCodeBase64(Ticket ticket) {
        try {
            String ticketData = String.format("CINEMATICA TRIO|TICKET-%06d|%s|%s|%d|%d|%d",
                ticket.getId(),
                ticket.getShowtime().getMovie().getTitle(),
                ticket.getShowtime().getStartTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                ticket.getShowtime().getHallNumber(),
                ticket.getRowNumber(),
                ticket.getSeatNumber()
            );
            
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.MARGIN, 2);
            
            BitMatrix bitMatrix = qrCodeWriter.encode(ticketData, BarcodeFormat.QR_CODE, 300, 300, hints);
            
            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    image.setRGB(x, y, bitMatrix.get(x, y) ? 0x000000 : 0xFFFFFF);
                }
            }
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", baos);
            byte[] imageBytes = baos.toByteArray();
            
            return Base64.getEncoder().encodeToString(imageBytes);
        } catch (WriterException | IOException e) {
            throw new RuntimeException("Ошибка генерации QR-кода", e);
        }
    }
}
