# api

Il servizio dei prestiti della Biblioteca civica di Valle Verde: catalogo, copie, iscritti,
prestiti, rinnovi e prenotazioni. Lo usano il banco dei prestiti, il catalogo online e avvisi.

API REST in Java 25 con Spring Boot, PostgreSQL e Flyway.

## Come si lavora su api

L'immagine di api la costruisce `./build.sh`, nella cartella sopra (vedi il README di Scaffale).
Per lavorare su api fuori da Docker serve Java 25. Il database è in Docker:
`docker compose up -d db`, dalla cartella sopra, una volta.

1. Installa la libreria dei giorni di chiusura (`closing-days`, del Comune) nella cartella Maven
   del tuo computer:

       ./gradlew -p closing-days publishToMavenLocal

2. Compila, esegui i test e crea il jar:

       ./gradlew clean build

3. Avvia il servizio:

       java -jar build/libs/scaffale-<versione>.jar

Il servizio risponde su http://localhost:8080. Per esempio:

    curl 'localhost:8080/api/books?q=calvino'
    curl -X POST localhost:8080/api/members -H 'Content-Type: application/json' \
      -d '{"cardNumber": "VV00001", "firstName": "Anna", "lastName": "Rossi"}'
    curl -X POST localhost:8080/api/loans -H 'Content-Type: application/json' \
      -d '{"inventoryNumber": "001001", "cardNumber": "VV00001"}'

## API

| Metodo | Percorso | Che cosa fa |
|---|---|---|
| GET | `/api/books?q=` | cerca nel catalogo, per titolo o autore |
| GET | `/api/books/{isbn}` | un libro |
| POST | `/api/books` | aggiunge un libro al catalogo |
| GET | `/api/books/{isbn}/copies` | le copie di un libro, con lo stato |
| POST | `/api/books/{isbn}/copies` | aggiunge una copia (numero d'inventario e collocazione) |
| GET | `/api/members/{cardNumber}` | un iscritto |
| POST | `/api/members` | iscrive una persona |
| POST | `/api/loans` | presta una copia (al massimo 5 prestiti per iscritto) |
| GET | `/api/loans?cardNumber=` | i prestiti aperti di un iscritto |
| POST | `/api/loans/{id}/return` | restituzione |
| POST | `/api/loans/{id}/renewal` | rinnovo di 15 giorni, una volta sola, se nessuno ha prenotato il libro |
| GET | `/api/reminders` | i prestiti che scadono domani (per avvisi) |
| POST | `/api/reservations` | prenota un libro |
| GET | `/api/books/{isbn}/reservations` | la coda delle prenotazioni di un libro |
| DELETE | `/api/reservations/{id}` | annulla una prenotazione |

## Problemi noti

- Il test dei promemoria (`ReminderApiTest`) fallisce l'ultimo giorno del mese: si riesegue il
  giorno dopo.
- Se cambi qualcosa in `closing-days`, ripeti il punto 1: altrimenti api usa la libreria che hai
  installato l'ultima volta, anche nell'immagine di `build.sh`.
- Se i test delle prenotazioni falliscono, ricrea il database e riesegui i test:
  `docker compose down -v && docker compose up -d db`.
