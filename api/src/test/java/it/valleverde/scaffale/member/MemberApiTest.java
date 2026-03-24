package it.valleverde.scaffale.member;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class MemberApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void registersAMember() throws Exception {
        String card = TestData.newMember(mvc);
        mvc.perform(get("/api/members/" + card))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Rossi"))
                .andExpect(jsonPath("$.registeredOn").value(LocalDate.now().toString()));
    }

    @Test
    void aMemberNeedsALastName() throws Exception {
        mvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cardNumber": "%s", "firstName": "Anna"}""".formatted(TestData.code())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void refusesACardAlreadyUsed() throws Exception {
        String card = TestData.newMember(mvc);
        mvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cardNumber": "%s", "firstName": "Bruno", "lastName": "Sala"}""".formatted(card)))
                .andExpect(status().isConflict());
    }
}
