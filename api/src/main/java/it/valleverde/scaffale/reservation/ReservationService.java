package it.valleverde.scaffale.reservation;

import it.valleverde.scaffale.book.BookRepository;
import it.valleverde.scaffale.member.MemberRepository;
import it.valleverde.scaffale.web.ConflictException;
import it.valleverde.scaffale.web.NotFoundException;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationService {

    private final ReservationRepository reservations;
    private final BookRepository books;
    private final MemberRepository members;

    ReservationService(ReservationRepository reservations, BookRepository books, MemberRepository members) {
        this.reservations = reservations;
        this.books = books;
        this.members = members;
    }

    @Transactional
    public Reservation reserve(String isbn, String cardNumber) {
        if (books.find(isbn).isEmpty()) {
            throw new NotFoundException("Nessun libro con ISBN " + isbn);
        }
        if (members.find(cardNumber).isEmpty()) {
            throw new NotFoundException("Nessun iscritto con la tessera " + cardNumber);
        }
        if (queue(isbn).stream().anyMatch(r -> r.cardNumber().equals(cardNumber))) {
            throw new ConflictException("L'iscritto ha già prenotato questo libro");
        }
        long id = reservations.insert(isbn, cardNumber, OffsetDateTime.now());
        return reservations.find(id).orElseThrow();
    }

    public List<Reservation> queue(String isbn) {
        return reservations.queue(isbn);
    }

    /** La posizione nella coda del libro, da 1; 0 se la prenotazione non è più in coda. */
    public int position(Reservation reservation) {
        List<Reservation> queue = queue(reservation.isbn());
        for (int i = 0; i < queue.size(); i++) {
            if (queue.get(i).id() == reservation.id()) {
                return i + 1;
            }
        }
        return 0;
    }

    @Transactional
    public void cancel(long id) {
        if (reservations.find(id).isEmpty()) {
            throw new NotFoundException("Nessuna prenotazione " + id);
        }
        reservations.setStatus(id, ReservationStatus.CANCELLED);
    }
}
