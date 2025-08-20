package com.example.new_market_spring_main.services;

import com.example.new_market_spring_main.models.Booking;
import com.example.new_market_spring_main.models.Notification;
import com.example.new_market_spring_main.repositories.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    // ---------------- CRUD ----------------
    public Notification createNotification(Notification notification) {
        return notificationRepository.save(notification);
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id).orElse(null);
    }

    public Notification updateNotification(Long id, Notification notificationDetails) {
        Notification notification = notificationRepository.findById(id).orElseThrow();
        notification.setMessage(notificationDetails.getMessage());
        notification.setSentAt(notificationDetails.getSentAt());
        notification.setCustomer(notificationDetails.getCustomer());
        notification.setRead(notificationDetails.isRead());
        notification.setType(notificationDetails.getType());
        notification.setRelatedEntityType(notificationDetails.getRelatedEntityType());
        notification.setRelatedEntityId(notificationDetails.getRelatedEntityId());
        return notificationRepository.save(notification);
    }

    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
    }

    // ---------------- Customer Notifications ----------------
    public List<Notification> getNotificationsForCustomer(Long customerId) {
        return notificationRepository.findByCustomerIdOrderBySentAtDesc(customerId);
    }

    public List<Notification> getUnreadNotificationsForCustomer(Long customerId) {
        return notificationRepository.findByCustomerIdAndReadFalseOrderBySentAtDesc(customerId);
    }

    public void markAsRead(Long notificationId) {
        notificationRepository.markAsRead(notificationId);
    }

    public void markAllAsRead(Long customerId) {
        notificationRepository.markAllAsRead(customerId);
    }

    public int getUnreadCount(Long customerId) {
        return notificationRepository.countByCustomerIdAndReadFalse(customerId);
    }

    // ---------------- Advanced Queries ----------------
    public List<Notification> getNotificationsByType(String type) {
        return notificationRepository.findByTypeOrderBySentAtDesc(type);
    }

    public List<Notification> getNotificationsByRelatedEntity(String entityType, Long entityId) {
        return notificationRepository.findByRelatedEntityTypeAndRelatedEntityIdOrderBySentAtDesc(entityType, entityId);
    }

    // ---------------- Booking Notifications ----------------
    public void notifyBookingCreated(Booking booking) {
        createBookingNotification(booking, "BOOKING_CREATED", "Your booking #" + booking.getId() + " is pending approval");
    }

    public void notifyBookingApproved(Booking booking) {
        createBookingNotification(booking, "BOOKING_APPROVED", "Your booking #" + booking.getId() + " has been approved");
    }

    public void notifyBookingRejected(Booking booking) {
        createBookingNotification(booking, "BOOKING_REJECTED", "Your booking #" + booking.getId() + " has been rejected. Reason: " + booking.getRejectionReason());
    }

    public void notifyBookingCancelled(Booking booking) {
        createBookingNotification(booking, "BOOKING_CANCELLED", "Your booking #" + booking.getId() + " has been cancelled");
    }

    private void createBookingNotification(Booking booking, String type, String message) {
        Notification notification = new Notification();
        notification.setMessage(message);
        notification.setCustomer(booking.getCustomer());
        notification.setSentAt(LocalDateTime.now());
        notification.setRead(false);
        notification.setType(type);
        notification.setRelatedEntityType("booking");
        notification.setRelatedEntityId(booking.getId());
        createNotification(notification);
    }
}
