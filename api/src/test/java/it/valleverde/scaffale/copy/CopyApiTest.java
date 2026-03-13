package it.valleverde.scaffale.copy;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import it.valleverde.scaffale.TestData;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CopyApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void addsACopyToABook() throws Exception {
        String number = TestData.newCopy(mvc, "9788817075367");
        mvc.perform(get("/api/books/9788817075367/copies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].inventoryNumber", hasItem(number)));
    }

    @Test
    void refusesAnInventoryNumberAlreadyUsed() throws Exception {
        mvc.perform(post("/api/books/9788817075367/copies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"inventoryNumber": "001001", "shelf": "NAR GIN 3"}"""))
                .andExpect(status().isConflict());
    }

    @Test
    void aCopyNeedsABookInTheCatalogue() throws Exception {
        mvc.perform(post("/api/books/9780000000000/copies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"inventoryNumber": "%s", "shelf": "NAR XXX 1"}""".formatted(TestData.code())))
                .andExpect(status().isNotFound());
    }
}
