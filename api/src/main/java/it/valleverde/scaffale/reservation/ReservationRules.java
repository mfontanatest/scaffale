package it.valleverde.scaffale.reservation;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Per quanti giorni una copia prenotata resta da parte (scaffale.reservations.*). */
@ConfigurationProperties("scaffale.reservations")
public record ReservationRules(int holdDays) {}
