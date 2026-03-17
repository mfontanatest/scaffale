package it.valleverde.scaffale.book;

import it.valleverde.scaffale.web.ConflictException;
import it.valleverde.scaffale.web.NotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
class BookController {

    private final BookRepository books;

    BookController(BookRepository books) {
        this.books = books;
    }

    // ?q= cerca nel titolo e nell'autore
    @GetMapping
    List<Book> search(@RequestParam(defaultValue = "") String q) {
        return books.search(q);
    }

    @GetMapping("/{isbn}")
    Book find(@PathVariable String isbn) {
        return books.find(isbn).orElseThrow(() -> new NotFoundException("Nessun libro con ISBN " + isbn));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Book add(@Valid @RequestBody NewBook request) {
        if (books.find(request.isbn()).isPresent()) {
            throw new ConflictException("Il libro con ISBN " + request.isbn() + " è già in catalogo");
        }
        Book book = new Book(request.isbn(), request.title(), request.author(), request.publishedYear());
        books.insert(book);
        return book;
    }

    record NewBook(
            @Pattern(regexp = "\\d{13}", message = "L'ISBN ha 13 cifre") String isbn,
            @NotBlank(message = "Manca il titolo") String title,
            @NotBlank(message = "Manca l'autore") String author,
            Integer publishedYear) {}
}
