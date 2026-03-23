package it.valleverde.scaffale.member;

import java.time.LocalDate;

public record Member(String cardNumber, String firstName, String lastName, String email, LocalDate registeredOn) {}
