package it.valleverde.scaffale.loan;

import it.valleverde.closingdays.ClosingDays;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

/** Le scadenze: se cadono in un giorno di chiusura, slittano al primo giorno di apertura. */
@Component
public class DueDates {

    private final ClosingDays closingDays;
    private final LoanRules rules;

    DueDates(ClosingDays closingDays, LoanRules rules) {
        this.closingDays = closingDays;
        this.rules = rules;
    }

    public LocalDate firstDueDate(LocalDate loanedOn) {
        return closingDays.nextOpenDay(loanedOn.plusDays(rules.durationDays()));
    }

    public LocalDate renewedDueDate(LocalDate dueOn) {
        return closingDays.nextOpenDay(dueOn.plusDays(rules.renewalDays()));
    }
}
