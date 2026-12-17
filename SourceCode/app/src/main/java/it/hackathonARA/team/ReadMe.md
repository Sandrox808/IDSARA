# Package `team`

Package di **componente**: contiene i dati del team e delle sue iscrizioni agli hackathon. È usato dall'Utente Registrato (crea il team, gestisce gli inviti), dal Membro del Team (iscrizione, consultazione) e dallo staff (team iscritti a un hackathon).

## Struttura

| Sottopackage | Stereotipo | Contenuto |
|---|---|---|
| `tEntity/` | Entity | `TeamDao`, `IscrizioneDao`, `TeamRecord`, `TeamDettaglioRecord` |

## Tabelle
- `team`: id e nome (unico senza distinzione tra maiuscole e minuscole).
- `membri_team`: un utente appartiene al massimo a un team (chiave primaria su `id_utente`).
- `iscrizione`: coppia team/hackathon; è la base per sottomissioni, richieste di supporto, segnalazioni e vincitore.
