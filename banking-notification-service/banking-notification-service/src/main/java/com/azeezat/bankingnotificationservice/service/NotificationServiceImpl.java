
package com.azeezat.bankingnotificationservice.service;

import com.azeezat.bankingnotificationservice.entity.Notification;
import com.azeezat.bankingnotificationservice.event.TransactionEvent;
import com.azeezat.bankingnotificationservice.repository.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository
    ) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional
    public void processTransactionEvent(TransactionEvent event) {

        if (event == null ||
                event.transactionReference() == null ||
                event.transactionReference().isBlank()) {

            throw new IllegalArgumentException(
                    "Transaction event and reference are required"
            );
        }

        List<Long> accountIds = Stream.of(
                        event.sourceAccountId(),
                        event.destinationAccountId()
                )
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (accountIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "Transaction event must contain an account ID"
            );
        }

        for (Long accountId : accountIds) {

            boolean alreadyExists =
                    notificationRepository
                            .existsByTransactionReferenceAndAccountId(
                                    event.transactionReference(),
                                    accountId
                            );

            if (alreadyExists) {
                continue;
            }

            String transactionType = resolveTransactionType(event);

            String title = buildTitle(transactionType, event, accountId);

            String message = buildMessage(
                    transactionType,
                    event,
                    accountId
            );

            Notification notification = Notification.builder()
                    .accountId(accountId)
                    .transactionReference(event.transactionReference())
                    .eventType(transactionType)
                    .title(title)
                    .message(message)
                    .amount(event.amount())
                    .currency(event.currency())
                    .read(false)
                    .build();

            notificationRepository.save(notification);
        }
    }

    private String resolveTransactionType(TransactionEvent event) {

        if (event.transactionType() != null &&
                !event.transactionType().isBlank()) {

            return event.transactionType().toUpperCase(Locale.ROOT);
        }

        if (event.eventType() != null &&
                !event.eventType().isBlank()) {

            return event.eventType().toUpperCase(Locale.ROOT);
        }

        return "TRANSACTION";
    }

    private String buildTitle(
            String transactionType,
            TransactionEvent event,
            Long accountId
    ) {

        return switch (transactionType) {

            case "DEPOSIT" -> "Deposit successful";

            case "WITHDRAWAL", "WITHDRAW" ->
                    "Withdrawal successful";

            case "TRANSFER" -> {

                if (Objects.equals(
                        accountId,
                        event.sourceAccountId()
                )) {
                    yield "Transfer sent";
                }

                yield "Transfer received";
            }

            default -> "Transaction update";
        };
    }

    private String buildMessage(
            String transactionType,
            TransactionEvent event,
            Long accountId
    ) {

        String amount = event.amount() == null
                ? "an unspecified amount"
                : event.amount().toPlainString();

        String currency = event.currency() == null
                ? ""
                : " " + event.currency();

        String formattedAmount = amount + currency;

        return switch (transactionType) {

            case "DEPOSIT" ->
                    "Your account has received a deposit of "
                            + formattedAmount + ".";

            case "WITHDRAWAL", "WITHDRAW" ->
                    "A withdrawal of " + formattedAmount
                            + " has been made from your account.";

            case "TRANSFER" -> {

                if (Objects.equals(
                        accountId,
                        event.sourceAccountId()
                )) {
                    yield "Your transfer of " + formattedAmount
                            + " was successful.";
                }

                yield "Your account has received a transfer of "
                        + formattedAmount + ".";
            }

            default -> {

                if (event.description() != null &&
                        !event.description().isBlank()) {
                    yield event.description();
                }

                yield "A transaction event has been recorded. "
                        + "Reference: " + event.transactionReference();
            }
        };
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Notification> getNotifications(
            Long accountId,
            Pageable pageable
    ) {

        return notificationRepository
                .findAllByAccountIdOrderByCreatedAtDesc(
                        accountId,
                        pageable
                );
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadNotificationCount(Long accountId) {

        return notificationRepository
                .countByAccountIdAndReadFalse(accountId);
    }

    @Override
    @Transactional
    public Notification markAsRead(
            Long notificationId,
            Long accountId
    ) {

        Notification notification = notificationRepository
                .findByIdAndAccountId(notificationId, accountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found"
                ));

        notification.setRead(true);

        return notificationRepository.save(notification);
    }
}
