package it.valleverde.closingdays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ClosingDaysTest {

    private final ClosingDays closingDays = new ClosingDays();

    @Test
    void sundaysAreClosed() {
        assertTrue(closingDays.isClosed(LocalDate.of(2026, 10, 25)));
        assertFalse(closingDays.isClosed(LocalDate.of(2026, 10, 26)));
    }

    @Test
    void easterMondayIsClosed() {
        // Pasqua 2026: 5 aprile; Pasqua 2027: 28 marzo.
        assertEquals(LocalDate.of(2026, 4, 5), ClosingDays.easter(2026));
        assertEquals(LocalDate.of(2027, 3, 28), ClosingDays.easter(2027));
        assertTrue(closingDays.isClosed(LocalDate.of(2026, 4, 6)));
    }

    @Test
    void thePatronSaintIsClosed() {
        assertTrue(closingDays.isClosed(LocalDate.of(2026, 9, 29)));
    }

    @Test
    void nextOpenDaySkipsTheClosedDays() {
        // Giovedì 24 dicembre 2026 è aperto; 25 e 26 sono feste, il 27 è domenica.
        assertEquals(LocalDate.of(2026, 12, 24), closingDays.nextOpenDay(LocalDate.of(2026, 12, 24)));
        assertEquals(LocalDate.of(2026, 12, 28), closingDays.nextOpenDay(LocalDate.of(2026, 12, 25)));
    }
}
