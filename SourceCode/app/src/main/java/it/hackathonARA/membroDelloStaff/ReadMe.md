# Package `membroDelloStaff`

Responsabilità del **Membro dello Staff** e delle sue specializzazioni: Mentore (classe `31`), Giudice (`32`), Organizzatore (`33`).

> Non ancora implementato: è previsto nelle prossime iterazioni.

## Responsabilità previste
- **Membro dello Staff**: consultare tutti gli hackathon; accedere alle sottomissioni degli hackathon a cui è assegnato.
- **Organizzatore**: creare hackathon (con Giudice e Mentori), aggiungere Mentori, gestire le segnalazioni, proclamare il team vincitore e avviare il pagamento del premio.
- **Mentore**: visualizzare le richieste di supporto, proporre call tramite il Calendar esterno, segnalare un team all'Organizzatore.
- **Giudice**: visualizzare le sottomissioni e valutarle con un giudizio scritto e un punteggio da 0 a 10.

## Struttura prevista
Come gli altri attori: `mSBoundary`, `mSControl`, `mSEntity`. I cambi di stato dell'hackathon sono candidati al pattern **State**, i servizi esterni (Calendar, Pagamento) al pattern **Adapter**.
