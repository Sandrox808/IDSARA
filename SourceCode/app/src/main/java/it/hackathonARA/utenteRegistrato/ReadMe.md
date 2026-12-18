# Package `utenteRegistrato`

Responsabilità dell'**Utente Registrato**: gestisce la propria partecipazione agli hackathon attraverso un team. Eredita le responsabilità del Visitatore (consultazione degli hackathon).

## Responsabilità

| Caso d'uso | Boundary | Control |
|---|---|---|
| Crea team | `creaTeam` | `LogicaTeam.creaTeam` |
| Invita utente | `invitaUtente` | `LogicaInviti.invitaUtente` |
| Visualizza inviti | `visualizzaInvitiRicevuti` | `LogicaInviti.visualizzaInvitiRicevuti` |
| Accetta invito | `accettaInvito` | `LogicaInviti.accettaInvito` |
| Rifiuta invito | `rifiutaInvito` | `LogicaInviti.rifiutaInvito` |
| Consulta dettaglio hackathon | `visualizzaDettaglioHackathon` | `LogicaHackathonUtente` |
| Visualizza notifiche | `visualizzaNotifiche` | `LogicaNotifiche` |

## Struttura
- `uRBoundary/UtenteRegistratoBoundary`: punto di ingresso. Ogni metodo riceve l'id dell'utente autenticato, che in futuro verrà letto dal token JWT.
- `uRControl/`: logica dei team, degli inviti e della consultazione completa.
- `uREntity/`: `UtenteDao`, `InvitoDao` e `NotificaDao`, con i relativi record. Le notifiche sono scritte dagli osservatori dell'hackathon (pattern Observer) e valgono per ogni utente registrato, staff compreso.

## Regole
- **Un solo team per utente.** È garantito sia dal codice (classe `10` obbligatoria) sia dal database (chiave primaria di `membri_team` su `id_utente`).
- Chi crea un team o accetta un invito passa dalla classe `10` (Registrato) alla `20` (Membro del Team). I suoi altri inviti in attesa vengono annullati.
- Invita solo un membro di un team, e invita nel proprio team. Si può invitare solo un utente di classe `10`.
- Per ogni coppia team/utente può esserci un solo invito in attesa.
- Se il team è iscritto a un hackathon non concluso, non può superarne la dimensione massima.
- Il nome del team è unico, senza distinzione tra maiuscole e minuscole.
- Tutte le scritture multiple (team, membro, classe, inviti) avvengono in un'unica transazione (`@Transactional`).

## Tabelle usate
`utente`, `team`, `membri_team`, `invito` (nuova, vedi `db/iterazione1.sql`), `iscrizione`, `hackathon`, `moderatore`.
