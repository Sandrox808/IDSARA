# Package `giudice`

Responsabilità del **Giudice** (classe `32`): valuta le sottomissioni dei team iscritti all'hackathon a cui è assegnato. Un account Giudice ha un solo scopo e non può far parte di un team.

## Responsabilità previste

| Caso d'uso | Regole |
|---|---|
| Visualizza sottomissioni | solo per gli hackathon in cui è il Giudice |
| Valuta sottomissione | voto da 0 a 10 **e** giudizio scritto, solo con l'hackathon `IN_VALUTAZIONE` |

## Struttura
- `gIBoundary/`, `gIControl/`, `gIEntity/`: da implementare. Le sottomissioni stanno nel package di componente `sottomissione`.
