package it.valleverde.scaffale.book;

import static org.hamcrest.Matchers.hasItems;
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
class BookApiTest {

    @Autowired
    MockMvc mvc;

    @Test
    void findsTheBooksOfAnAuthor() throws Exception {
        mvc.perform(get("/api/books").param("q", "calvino"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].title", hasItems("Il barone rampante", "Marcovaldo")));
    }

    @Test
    void findsABookByIsbn() throws Exception {
        mvc.perform(get("/api/books/9788815881397"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Il barone rampante"));
    }

    @Test
    void anUnknownIsbnIsNotFound() throws Exception {
        mvc.perform(get("/api/books/9780000000000"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addsABook() throws Exception {
        String isbn = TestData.isbn();
        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isbn": "%s", "title": "Lessico famigliare", "author": "Natalia Ginzburg"}"""
                                .formatted(isbn)))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/books/" + isbn))
                .andExpect(jsonPath("$.author").value("Natalia Ginzburg"));
    }

    @Test
    void refusesAnIsbnAlreadyInTheCatalogue() throws Exception {
        mvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isbn": "9788815881397", "title": "Il barone rampante", "author": "Italo Calvino"}"""))
                .andExpect(status().isConflict());
    }
}
