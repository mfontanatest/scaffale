package it.valleverde.scaffale.loan;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class DueDatesTest {

    @Autowired
    DueDates dueDates;

    @Test
    void aDueDateOnAHolidayMovesToTheNextOpenDay() {
        // 1 aprile + 30 giorni = 1 maggio, festa: si va al 2 maggio, sabato, aperto.
        assertThat(dueDates.firstDueDate(LocalDate.of(2026, 4, 1))).isEqualTo(LocalDate.of(2026, 5, 2));
    }
}
