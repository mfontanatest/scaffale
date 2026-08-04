package it.valleverde.closingdays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ClosingDaysTest {

    private final ClosingDays offices = ClosingDays.offices();
    private final ClosingDays library = ClosingDays.library();

    @Test
    void sundaysAreClosed() {
        assertTrue(offices.isClosed(LocalDate.of(2026, 10, 25)));
        assertFalse(offices.isClosed(LocalDate.of(2026, 10, 26)));
    }

    @Test
    void easterMondayIsClosed() {
        // Pasqua 2026: 5 aprile; Pasqua 2027: 28 marzo.
        assertEquals(LocalDate.of(2026, 4, 5), ClosingDays.easter(2026));
        assertEquals(LocalDate.of(2027, 3, 28), ClosingDays.easter(2027));
        assertTrue(offices.isClosed(LocalDate.of(2026, 4, 6)));
    }

    @Test
    void thePatronSaintIsClosed() {
        assertTrue(offices.isClosed(LocalDate.of(2026, 9, 29)));
    }

    @Test
    void theLibraryClosesInAugust() {
        assertTrue(library.isClosed(LocalDate.of(2026, 8, 10)));
        assertTrue(library.isClosed(LocalDate.of(2026, 8, 23)));
        assertFalse(library.isClosed(LocalDate.of(2026, 8, 24)));
        assertFalse(offices.isClosed(LocalDate.of(2026, 8, 10)));
    }

    @Test
    void nextOpenDaySkipsTheClosedDays() {
        // Giovedì 24 dicembre 2026 è aperto; 25 e 26 sono feste, il 27 è domenica.
        assertEquals(LocalDate.of(2026, 12, 24), offices.nextOpenDay(LocalDate.of(2026, 12, 24)));
        assertEquals(LocalDate.of(2026, 12, 28), offices.nextOpenDay(LocalDate.of(2026, 12, 25)));
        assertEquals(LocalDate.of(2026, 8, 24), library.nextOpenDay(LocalDate.of(2026, 8, 12)));
    }
}
