
package com.azeezat.bankingnotificationservice.service;

import com.azeezat.bankingnotificationservice.entity.Notification;
import com.azeezat.bankingnotificationservice.event.TransactionEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationService {

    void processTransactionEvent(TransactionEvent event);

    Page<Notification> getNotifications(
            Long accountId,
            Pageable pageable
    );

    long getUnreadNotificationCount(Long accountId);

    Notification markAsRead(Long notificationId, Long accountId);
}
