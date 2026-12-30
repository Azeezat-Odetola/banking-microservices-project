
package com.azeezat.bankingnotificationservice.controller;

import com.azeezat.bankingnotificationservice.dto.NotificationResponse;
import com.azeezat.bankingnotificationservice.entity.Notification;
import com.azeezat.bankingnotificationservice.service.NotificationService;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@Validated
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService
    ) {
        this.notificationService = notificationService;
    }

    @GetMapping("/accounts/{accountId}")
    public ResponseEntity<Page<NotificationResponse>> getNotifications(
            @PathVariable @Positive Long accountId,
            @PageableDefault(size = 10, sort = "createdAt")
            Pageable pageable
    ) {

        Page<NotificationResponse> notifications =
                notificationService
                        .getNotifications(accountId, pageable)
                        .map(this::toResponse);

        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/accounts/{accountId}/unread-count")
    public ResponseEntity<Long> getUnreadNotificationCount(
            @PathVariable @Positive Long accountId
    ) {

        return ResponseEntity.ok(
                notificationService.getUnreadNotificationCount(accountId)
        );
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<NotificationResponse> markAsRead(
            @PathVariable @Positive Long notificationId,
            @RequestParam @Positive Long accountId
    ) {

        Notification notification =
                notificationService.markAsRead(
                        notificationId,
                        accountId
                );

        return ResponseEntity.ok(toResponse(notification));
    }

    private NotificationResponse toResponse(Notification notification) {

        return new NotificationResponse(
                notification.getId(),
                notification.getAccountId(),
                notification.getTransactionReference(),
                notification.getEventType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getAmount(),
                notification.getCurrency(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}
