package it.valleverde.scaffale.reservation;

public enum ReservationStatus {
    // in coda
    WAITING,
    // una copia è da parte, fino a readyUntil
    READY,
    COLLECTED,
    CANCELLED
}
