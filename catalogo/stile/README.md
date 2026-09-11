# @valleverde/stile

I colori e i caratteri dei siti del Comune di Valle Verde, copiati dal repository del sito del
Comune. Il registro npm del Comune non si raggiunge dalla rete della biblioteca.

Il catalogo usa il pacchetto, non questa cartella. Dopo ogni modifica crea di nuovo il pacchetto,
dalla cartella `catalogo`:

    mkdir -p vendor && npm pack ./stile --pack-destination vendor
