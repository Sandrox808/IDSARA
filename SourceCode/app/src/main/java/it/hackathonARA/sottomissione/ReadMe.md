# Package `sottomissione`

Package di **componente**: contiene i dati della sottomissione, cioè il lavoro consegnato da un team iscritto a un hackathon. Il Membro del Team la invia e la aggiorna, il Giudice la valuta, lo staff la consulta.

## Struttura

| Sottopackage | Stereotipo | Contenuto |
|---|---|---|
| `sEntity/` | Entity | `SottomissioneDao`, `SottomissioneRecord` |

## Regole sui dati
- Al massimo una sottomissione per coppia team/hackathon (chiave primaria `id_team, id_hackathon`), che deve corrispondere a un'iscrizione.
- Il voto va da 0 a 10 e si assegna insieme al giudizio scritto: il database rifiuta un voto senza giudizio e viceversa.
- Lo staff le consulta con `elencaPerHackathon`, il Giudice le valuta con `valuta`, l'Organizzatore controlla con `contaValutazioni` che siano tutte giudicate prima della proclamazione.
