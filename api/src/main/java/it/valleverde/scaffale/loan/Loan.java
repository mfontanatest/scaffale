package it.valleverde.scaffale.loan;

import java.time.LocalDate;

public record Loan(
        long id,
        String inventoryNumber,
        String cardNumber,
        LocalDate loanedOn,
        LocalDate dueOn,
        LocalDate returnedOn,
        int renewals) {}
