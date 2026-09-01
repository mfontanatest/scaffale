#!/bin/sh
# Costruisce le 3 immagini di Scaffale: api, catalogo e avvisi.
# Ogni `docker build` esegue i test del suo componente: se un test fallisce, l'immagine non c'è.
# Prima di eseguirlo, segui «Come si costruisce» nel README.
set -e
cd "$(dirname "$0")"

# La versione è anno.mese.numero di commit, uguale per i 3 componenti.
VERSIONE="$(date +%Y).$(date +%-m).$(git rev-list --count HEAD)"
echo "==> versione $VERSIONE"
sed -i '' "s/^version=.*/version=$VERSIONE/" api/gradle.properties
sed -i '' "s/^  \"version\": \".*\"/  \"version\": \"$VERSIONE\"/" catalogo/package.json
sed -i '' "s/^version = \".*\"/version = \"$VERSIONE\"/" avvisi/Cargo.toml
export TAG="$VERSIONE"

echo "==> api"
# closing-days: quella installata con publishToMavenLocal (vedi il README di api).
rm -rf api/maven-locale
cp -R "$HOME/.m2/repository/it/valleverde" api/maven-locale
docker compose build api

echo "==> catalogo"
docker compose build catalogo

echo "==> avvisi"
docker compose build avvisi

echo "==> fatto: le immagini hanno il tag $TAG"
