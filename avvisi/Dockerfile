# syntax=docker/dockerfile:1
# L'immagine di avvisi: test e build con cargo, poi un'immagine Debian con il solo programma.
FROM rust:latest AS build
WORKDIR /src
COPY . .
# I test, poi il programma: se un test fallisce l'immagine non c'è.
RUN cargo test --release && cargo build --release && cp target/release/avvisi /avvisi

FROM debian:stable-slim
COPY --from=build /avvisi /usr/local/bin/avvisi
ENV PORT=8080
EXPOSE 8080
ENTRYPOINT ["/usr/local/bin/avvisi"]
