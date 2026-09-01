# syntax=docker/dockerfile:1
# L'immagine di api: `docker build` compila, esegue i test e crea l'immagine.
#
# I test vogliono PostgreSQL. Lo stage `build` parte dall'immagine di PostgreSQL e ci aggiunge il JDK:
# nello stesso RUN avvia un PostgreSQL nuovo e vuoto, esegue i test, crea il jar e ferma il database.
# Se un test fallisce, il RUN fallisce e l'immagine non c'è.
FROM postgres:17 AS build
COPY --from=eclipse-temurin:25-jdk /opt/java/openjdk /opt/java/openjdk
ENV JAVA_HOME=/opt/java/openjdk \
    PATH=/opt/java/openjdk/bin:$PATH
# Tutto gira come utente postgres: PostgreSQL non parte come root.
WORKDIR /src
RUN chown postgres:postgres /src
USER postgres
COPY --chown=postgres:postgres gradlew settings.gradle.kts build.gradle.kts gradle.properties ./
COPY --chown=postgres:postgres gradle gradle
# closing-days arriva già compilata dalla cartella Maven del computer: build.sh la copia in
# maven-locale/ prima della build. Così non si ricompila a ogni versione (Marco, settembre 2026).
COPY --chown=postgres:postgres maven-locale /var/lib/postgresql/.m2/repository/it/valleverde
COPY --chown=postgres:postgres src src
# La cache di Gradle (wrapper e dipendenze) resta tra una build e l'altra sullo stesso computer.
RUN --mount=type=cache,target=/var/lib/postgresql/.gradle,uid=999,gid=999 <<'EOF'
set -e
initdb -D /tmp/pg -U scaffale --auth=trust > /dev/null
pg_ctl -D /tmp/pg -o "-c listen_addresses=localhost" -l /tmp/pg.log -w start > /dev/null
createdb -U scaffale scaffale
esito=0
./gradlew --no-daemon build || esito=$?
pg_ctl -D /tmp/pg -m fast -w stop > /dev/null
echo "==> test: $(cat build/test-results/test/*.xml | grep -c '<testcase ') eseguiti"
if [ "$esito" -ne 0 ]; then
  echo "==> le cause più frequenti, dai rapporti dei test:"
  grep -ho -e 'Caused by: [^&]*' -e '<failure message="[^"]*"' build/test-results/test/*.xml \
    | awk 'length < 200' | sort | uniq -c | sort -rn | head -5
fi
[ "$esito" -eq 0 ]
cp "$(ls build/libs/scaffale-*.jar | grep -v -- -plain)" app.jar
EOF

FROM eclipse-temurin:latest
COPY --from=build /src/app.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
