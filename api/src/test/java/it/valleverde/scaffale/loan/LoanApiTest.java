package it.valleverde.scaffale.loan;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LoanApiTest {

    // Marcovaldo: i test aggiungono le loro copie e le prestano.
    static final String MARCOVALDO = "9788873091141";

    @Autowired
    MockMvc mvc;

    @Test
    void lendsACopyForThirtyDays() throws Exception {
        String card = TestData.newMember(mvc);
        String copy = TestData.newCopy(mvc, MARCOVALDO);
        LocalDate due = ClosingDays.library().nextOpenDay(LocalDate.now().plusDays(30));

        mvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"inventoryNumber": "%s", "cardNumber": "%s"}""".formatted(copy, card)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dueOn").value(due.toString()));
    }

    @Test
    void refusesACopyAlreadyOnLoan() throws Exception {
        String copy = TestData.newCopy(mvc, MARCOVALDO);
        TestData.lend(mvc, copy, TestData.newMember(mvc));

        mvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"inventoryNumber": "%s", "cardNumber": "%s"}"""
                                .formatted(copy, TestData.newMember(mvc))))
                .andExpect(status().isConflict());
    }

    @Test
    void returnsACopy() throws Exception {
        String copy = TestData.newCopy(mvc, MARCOVALDO);
        long loan = TestData.lend(mvc, copy, TestData.newMember(mvc));

        mvc.perform(post("/api/loans/" + loan + "/return"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnedOn").value(LocalDate.now().toString()));
        mvc.perform(get("/api/books/" + MARCOVALDO + "/copies"))
                .andExpect(jsonPath("$[?(@.inventoryNumber == '%s')].status".formatted(copy)).value("AVAILABLE"));
    }

    // Il limite si era perso nel merge delle prenotazioni: questo test lo tiene fermo.
    @Test
    void refusesTheSixthLoan() throws Exception {
        String card = TestData.newMember(mvc);
        for (int i = 0; i < 5; i++) {
            TestData.lend(mvc, TestData.newCopy(mvc, MARCOVALDO), card);
        }

        mvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"inventoryNumber": "%s", "cardNumber": "%s"}"""
                                .formatted(TestData.newCopy(mvc, MARCOVALDO), card)))
                .andExpect(status().isConflict());
    }
}
