package it.valleverde.scaffale.copy;

import it.valleverde.scaffale.book.BookRepository;
import it.valleverde.scaffale.web.ConflictException;
import it.valleverde.scaffale.web.NotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books/{isbn}/copies")
class CopyController {

    private final BookRepository books;
    private final CopyRepository copies;

    CopyController(BookRepository books, CopyRepository copies) {
        this.books = books;
        this.copies = copies;
    }

    @GetMapping
    List<BookCopy> list(@PathVariable String isbn) {
        requireBook(isbn);
        return copies.findByBook(isbn);
    }

    // Il numero d'inventario lo assegna il registro d'ingresso, non Scaffale.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    BookCopy add(@PathVariable String isbn, @Valid @RequestBody NewCopy request) {
        requireBook(isbn);
        if (copies.find(request.inventoryNumber()).isPresent()) {
            throw new ConflictException("Il numero d'inventario " + request.inventoryNumber() + " è già usato");
        }
        BookCopy copy = new BookCopy(request.inventoryNumber(), isbn, request.shelf(), CopyStatus.AVAILABLE);
        copies.insert(copy);
        return copy;
    }

    private void requireBook(String isbn) {
        if (books.find(isbn).isEmpty()) {
            throw new NotFoundException("Nessun libro con ISBN " + isbn);
        }
    }

    record NewCopy(
            @NotBlank(message = "Manca il numero d'inventario") String inventoryNumber,
            @NotBlank(message = "Manca la collocazione") String shelf) {}
}
