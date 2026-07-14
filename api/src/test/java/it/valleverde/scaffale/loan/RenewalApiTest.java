package it.valleverde.scaffale.loan;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import it.valleverde.closingdays.ClosingDays;
import it.valleverde.scaffale.TestData;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;

// Le durate sono scritte qui, così i test non dipendono da application.properties (Sara).
@SpringBootTest(properties = {"scaffale.loans.duration-days=30", "scaffale.loans.renewal-days=15"})
@AutoConfigureMockMvc
class RenewalApiTest {

    static final String GATTOPARDO = "9788816987166";

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcClient jdbc;

    @Test
    void renewsALoanOnceForFifteenDays() throws Exception {
        long loan = TestData.lend(mvc, TestData.newCopy(mvc, GATTOPARDO), TestData.newMember(mvc));
        LocalDate firstDue = ClosingDays.library().nextOpenDay(LocalDate.now().plusDays(30));
        LocalDate renewedDue = ClosingDays.library().nextOpenDay(firstDue.plusDays(15));

        mvc.perform(post("/api/loans/" + loan + "/renewal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dueOn").value(renewedDue.toString()))
                .andExpect(jsonPath("$.renewals").value(1));
    }

    @Test
    void refusesASecondRenewal() throws Exception {
        long loan = TestData.lend(mvc, TestData.newCopy(mvc, GATTOPARDO), TestData.newMember(mvc));
        mvc.perform(post("/api/loans/" + loan + "/renewal")).andExpect(status().isOk());

        mvc.perform(post("/api/loans/" + loan + "/renewal")).andExpect(status().isConflict());
    }

    @Test
    void refusesAnExpiredLoan() throws Exception {
        long loan = TestData.lend(mvc, TestData.newCopy(mvc, GATTOPARDO), TestData.newMember(mvc));
        jdbc.sql("update loan set due_on = :day where id = :id")
                .param("day", LocalDate.now().minusDays(1))
                .param("id", loan)
                .update();

        mvc.perform(post("/api/loans/" + loan + "/renewal")).andExpect(status().isConflict());
    }

    @Test
    void refusesWhenSomeoneIsWaitingForTheBook() throws Exception {
        String isbn = TestData.newBook(mvc);
        long loan = TestData.lend(mvc, TestData.newCopy(mvc, isbn), TestData.newMember(mvc));
        mvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isbn": "%s", "cardNumber": "%s"}""".formatted(isbn, TestData.newMember(mvc))))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/loans/" + loan + "/renewal")).andExpect(status().isConflict());
    }
}
