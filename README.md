# Scaffale

Il servizio dei prestiti della Biblioteca civica di Valle Verde. Un repository, un componente:

| Cartella | Che cosa fa | Linguaggio | Chi lo segue |
|---|---|---|---|
| `api/` | l'API dei prestiti: libri, copie, iscritti, prestiti, rinnovi, prenotazioni | Java 25, Spring Boot, PostgreSQL | Marco, Luca, Sara |

## Come si avvia

Serve Docker:

    docker compose up -d --build

| Indirizzo | Che cosa |
|---|---|
| http://localhost:18081/api/books | api |
