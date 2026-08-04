package it.valleverde.closingdays;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.MonthDay;
import java.util.Set;

/**
 * I giorni in cui gli uffici del Comune di Valle Verde sono chiusi: le domeniche, le feste
 * nazionali, il lunedì dell'Angelo, il patrono (San Michele, 29 settembre) e, per la biblioteca,
 * la chiusura estiva.
 */
public final class ClosingDays {

    private static final Set<MonthDay> HOLIDAYS = Set.of(
            MonthDay.of(1, 1),   // Capodanno
            MonthDay.of(1, 6),   // Epifania
            MonthDay.of(4, 25),  // Festa della Liberazione
            MonthDay.of(5, 1),   // Festa del lavoro
            MonthDay.of(6, 2),   // Festa della Repubblica
            MonthDay.of(8, 15),  // Ferragosto
            MonthDay.of(9, 29),  // San Michele, patrono di Valle Verde
            MonthDay.of(11, 1),  // Ognissanti
            MonthDay.of(12, 8),  // Immacolata
            MonthDay.of(12, 25), // Natale
            MonthDay.of(12, 26)  // Santo Stefano
    );

    // Chiusura estiva della biblioteca: dal 10 al 23 agosto compresi.
    private static final MonthDay SUMMER_FROM = MonthDay.of(8, 10);
    private static final MonthDay SUMMER_TO = MonthDay.of(8, 23);

    private final boolean summerClosure;

    private ClosingDays(boolean summerClosure) {
        this.summerClosure = summerClosure;
    }

    /** I giorni di chiusura degli uffici comunali. */
    public static ClosingDays offices() {
        return new ClosingDays(false);
    }

    /** I giorni di chiusura della biblioteca civica: quelli degli uffici più la chiusura estiva. */
    public static ClosingDays library() {
        return new ClosingDays(true);
    }

    public boolean isClosed(LocalDate day) {
        if (day.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return true;
        }
        MonthDay monthDay = MonthDay.from(day);
        if (HOLIDAYS.contains(monthDay)) {
            return true;
        }
        if (day.equals(easter(day.getYear()).plusDays(1))) {
            return true;
        }
        return summerClosure && !monthDay.isBefore(SUMMER_FROM) && !monthDay.isAfter(SUMMER_TO);
    }

    /** Il giorno stesso, se è aperto, altrimenti il primo giorno di apertura dopo. */
    public LocalDate nextOpenDay(LocalDate day) {
        LocalDate candidate = day;
        while (isClosed(candidate)) {
            candidate = candidate.plusDays(1);
        }
        return candidate;
    }

    /** La domenica di Pasqua, con l'algoritmo di Meeus, Jones e Butcher. */
    static LocalDate easter(int year) {
        int a = year % 19;
        int b = year / 100;
        int c = year % 100;
        int d = b / 4;
        int e = b % 4;
        int f = (b + 8) / 25;
        int g = (b - f + 1) / 3;
        int h = (19 * a + b - d - g + 15) % 30;
        int i = c / 4;
        int k = c % 4;
        int l = (32 + 2 * e + 2 * i - h - k) % 7;
        int m = (a + 11 * h + 22 * l) / 451;
        int month = (h + l - 7 * m + 114) / 31;
        int day = (h + l - 7 * m + 114) % 31 + 1;
        return LocalDate.of(year, month, day);
    }
}
