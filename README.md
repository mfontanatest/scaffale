# Scaffale

Il servizio dei prestiti della Biblioteca civica di Valle Verde. Un repository, 3 componenti:

| Cartella | Che cosa fa | Linguaggio | Chi lo segue |
|---|---|---|---|
| `api/` | l'API dei prestiti: libri, copie, iscritti, prestiti, rinnovi, prenotazioni | Java 25, Spring Boot, PostgreSQL | Marco, Luca, Sara |
| `catalogo/` | il catalogo online, per il pubblico | TypeScript, React, Vite | Elena |
| `avvisi/` | i promemoria dei prestiti che scadono domani | Rust, Axum | Luca |

## Come si avvia

Serve Docker:

    docker compose up -d --build

| Indirizzo | Che cosa |
|---|---|
| http://localhost:18080 | il catalogo, e `/api/` passa ad api |
| http://localhost:18081/api/books | api |
| http://localhost:18082/reminders | avvisi: i promemoria di domani |
