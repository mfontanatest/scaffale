package it.valleverde.scaffale.loan;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Le regole dei prestiti, da application.properties (scaffale.loans.*). */
@ConfigurationProperties("scaffale.loans")
public record LoanRules(int durationDays, int renewalDays) {}
