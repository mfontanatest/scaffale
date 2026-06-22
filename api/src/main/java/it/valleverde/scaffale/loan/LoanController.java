package it.valleverde.scaffale.loan;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
@RequestMapping("/api")
class LoanController {

    private final LoanService service;

    LoanController(LoanService service) {
        this.service = service;
    }

    @PostMapping("/loans")
    @ResponseStatus(HttpStatus.CREATED)
    Loan lend(@Valid @RequestBody NewLoan request) {
        return service.lend(request.inventoryNumber(), request.cardNumber());
    }

    @GetMapping("/loans")
    List<Loan> openLoans(@RequestParam String cardNumber) {
        return service.openLoans(cardNumber);
    }

    @PostMapping("/loans/{id}/return")
    Loan returnCopy(@PathVariable long id) {
        return service.returnCopy(id);
    }

    @PostMapping("/loans/{id}/renewal")
    Loan renew(@PathVariable long id) {
        return service.renew(id);
    }

    // La lista per il promemoria della sera (lo manda il server di posta del Comune).
    @GetMapping("/reminders")
    List<Loan> reminders() {
        return service.dueTomorrow();
    }

    record NewLoan(
            @NotBlank(message = "Manca il numero d'inventario") String inventoryNumber,
            @NotBlank(message = "Manca il numero della tessera") String cardNumber) {}
}
