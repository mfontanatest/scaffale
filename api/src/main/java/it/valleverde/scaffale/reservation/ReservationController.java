package it.valleverde.scaffale.reservation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class ReservationController {

    private final ReservationService service;

    ReservationController(ReservationService service) {
        this.service = service;
    }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    ReservationView reserve(@Valid @RequestBody NewReservation request) {
        return view(service.reserve(request.isbn(), request.cardNumber()));
    }

    @GetMapping("/books/{isbn}/reservations")
    List<ReservationView> queue(@PathVariable String isbn) {
        return service.queue(isbn).stream().map(this::view).toList();
    }

    @DeleteMapping("/reservations/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void cancel(@PathVariable long id) {
        service.cancel(id);
    }

    private ReservationView view(Reservation r) {
        return new ReservationView(
                r.id(), r.isbn(), r.cardNumber(), r.status(), service.position(r), r.inventoryNumber(), r.readyUntil());
    }

    record NewReservation(
            @NotBlank(message = "Manca l'ISBN") String isbn,
            @NotBlank(message = "Manca il numero della tessera") String cardNumber) {}

    record ReservationView(
            long id,
            String isbn,
            String cardNumber,
            ReservationStatus status,
            int position,
            String inventoryNumber,
            LocalDate readyUntil) {}
}
