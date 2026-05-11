package it.valleverde.scaffale.reservation;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record Reservation(
        long id,
        String isbn,
        String cardNumber,
        OffsetDateTime reservedAt,
        ReservationStatus status,
        String inventoryNumber,
        LocalDate readyUntil) {}
