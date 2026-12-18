# Package `giudice`

Responsabilità del **Giudice** (classe `32`): valuta le sottomissioni dei team iscritti all'hackathon a cui è assegnato. Un account Giudice ha un solo scopo, non fa parte di un team ed è assegnato a un solo hackathon, scelto dall'Organizzatore alla creazione.

## Responsabilità

| Caso d'uso | Boundary | Control |
|---|---|---|
| Visualizza sottomissioni | `visualizzaSottomissioni` | `membroDelloStaff.LogicaConsultazioneStaff` |
| Valuta sottomissione | `valutaSottomissione` | `LogicaValutazione` |

## Struttura
- `gIBoundary/GiudiceBoundary`: punto di ingresso; controlla id, voto (0–10) e giudizio (obbligatorio, massimo 2000 caratteri).
- `gIControl/LogicaValutazione`: registra la valutazione.
- `gIEntity/`: vuoto; le sottomissioni stanno nel package di componente `sottomissione`.

## Regole
- La valutazione è composta da un **breve giudizio scritto** e da un **punteggio da 0 a 10**, come chiede la traccia. Il database rifiuta un voto senza giudizio e viceversa.
- Si valuta solo quando l'hackathon è **in valutazione**: lo decide la fase dell'hackathon (pattern State).
- Un Giudice valuta solo le sottomissioni del proprio hackathon.
- Fino alla proclamazione del vincitore il Giudice può correggere una valutazione; dopo, l'hackathon è concluso e la fase non lo consente più.
- Quando tutte le sottomissioni sono valutate, l'Organizzatore può proclamare il vincitore.
