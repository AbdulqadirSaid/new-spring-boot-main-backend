package com.example.new_market_spring_main.repositories;

import com.example.new_market_spring_main.models.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByCustomerIdOrderBySentAtDesc(Long customerId);
    List<Notification> findByCustomerIdAndReadFalseOrderBySentAtDesc(Long customerId);
    int countByCustomerIdAndReadFalse(Long customerId);

    @Modifying
    @Query("UPDATE Notification n SET n.read = true WHERE n.id = :id")
    void markAsRead(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Notification n SET n.read = true WHERE n.customer.id = :customerId")
    void markAllAsRead(@Param("customerId") Long customerId);
    List<Notification> findByTypeOrderBySentAtDesc(String type);
    List<Notification> findByRelatedEntityTypeAndRelatedEntityIdOrderBySentAtDesc(String entityType, Long entityId);
}
