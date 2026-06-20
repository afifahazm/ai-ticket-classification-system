package com.example.ticketsystem.repository;

import com.example.ticketsystem.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    long countByIsReadFalse();

    List<Notification>
    findTop5ByOrderByCreatedAtDesc();

}