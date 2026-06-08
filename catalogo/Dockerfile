# syntax=docker/dockerfile:1
# L'immagine del catalogo: test e build con Node, poi nginx con i file statici.
FROM node:latest AS build
WORKDIR /src
COPY package.json ./
RUN npm install
COPY . .
# I test di Vitest, poi la build di Vite: se un test fallisce l'immagine non c'è.
RUN npx vitest run && npm run build

FROM nginx:latest
# nginx scrive la configurazione dal modello all'avvio, con le variabili d'ambiente (vedi compose.yaml).
COPY nginx.conf.template /etc/nginx/templates/default.conf.template
COPY --from=build /src/dist /usr/share/nginx/html
EXPOSE 8080
