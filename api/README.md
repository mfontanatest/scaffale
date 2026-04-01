# api

Il servizio dei prestiti della Biblioteca civica di Valle Verde.

## Come si avvia

Prima di tutto installa la libreria dei giorni di chiusura del Comune nella cartella Maven del tuo
computer (la prima volta e ogni volta che cambia):

    ./gradlew -p closing-days publishToMavenLocal

Poi avvia il database, dalla cartella sopra:

    docker compose up -d db

E infine, in questa cartella:

    ./gradlew bootRun
