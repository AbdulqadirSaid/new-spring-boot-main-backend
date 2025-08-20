package com.example.new_market_spring_main.controllers;

import com.example.new_market_spring_main.dto.NotificationDTO;
import com.example.new_market_spring_main.models.Notification;
import com.example.new_market_spring_main.services.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:3000")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // Convert Entity -> DTO
    private NotificationDTO convertToDTO(Notification n) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(n.getId());
        dto.setMessage(n.getMessage());
        dto.setSentAt(n.getSentAt());
        dto.setRead(n.isRead());
        dto.setType(n.getType());
        dto.setCustomerId(n.getCustomer() != null ? n.getCustomer().getId() : null);
        dto.setRelatedEntityType(n.getRelatedEntityType());
        dto.setRelatedEntityId(n.getRelatedEntityId());
        return dto;
    }

    @GetMapping
    public ResponseEntity<List<NotificationDTO>> getAllNotifications() {
        List<NotificationDTO> list = notificationService.getAllNotifications()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationDTO> getById(@PathVariable Long id) {
        Notification n = notificationService.getNotificationById(id);
        return n != null ? ResponseEntity.ok(convertToDTO(n)) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<NotificationDTO> create(@RequestBody Notification notification) {
        Notification n = notificationService.createNotification(notification);
        return ResponseEntity.ok(convertToDTO(n));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NotificationDTO> update(@PathVariable Long id, @RequestBody Notification notification) {
        Notification n = notificationService.updateNotification(id, notification);
        return ResponseEntity.ok(convertToDTO(n));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        notificationService.deleteNotification(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<NotificationDTO>> getCustomerNotifications(@PathVariable Long customerId) {
        List<NotificationDTO> list = notificationService.getNotificationsForCustomer(customerId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/customer/{customerId}/unread")
    public ResponseEntity<Integer> getUnreadCount(@PathVariable Long customerId) {
        return ResponseEntity.ok(notificationService.getUnreadCount(customerId));
    }

    @PatchMapping("/{id}/mark-as-read")
    public ResponseEntity<NotificationDTO> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ResponseEntity.ok(convertToDTO(notificationService.getNotificationById(id)));
    }

    @PatchMapping("/customer/{customerId}/mark-all-read")
    public ResponseEntity<Void> markAllRead(@PathVariable Long customerId) {
        notificationService.markAllAsRead(customerId);
        return ResponseEntity.noContent().build();
    }
}
