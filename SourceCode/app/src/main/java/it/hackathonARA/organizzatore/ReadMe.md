# Package `organizzatore`

Responsabilità dell'**Organizzatore** (classe `33`): crea gli hackathon, ne sceglie lo staff e ne guida il ciclo di vita. Il suo account non nasce da un caso d'uso: viene inserito a mano nel database (vedi `db/iterazione2.sql`). Un Organizzatore gestisce solo gli hackathon che ha creato.

## Responsabilità

| Caso d'uso | Boundary | Control | Pattern | Stato |
|---|---|---|---|---|
| Crea hackathon (con Giudice e Mentori) | `creaHackathon` | `LogicaCreazioneHackathon` | Builder | ✅ |
| Aggiungi mentore | `aggiungiMentore` | `LogicaStaffHackathon` | State | ✅ |
| Avanza stato | `avanzaStato` | `LogicaAvanzamentoHackathon` | State | ✅ |
| Proclama vincitore | | | State + Observer | iterazione 3 |
| Gestisci segnalazioni | | | | iterazione 4 |

## Struttura
- `oRBoundary/OrganizzatoreBoundary`: punto di ingresso. Ogni metodo riceve l'id dell'utente autenticato; le mail dello staff vengono controllate e messe in minuscolo.
- `oRControl/DatiNuovoHackathon`: dati inseriti dall'Organizzatore, non ancora controllati. Sta nel Control perché è il Control a riceverli: la dipendenza va solo da Boundary a Control.
- `oRControl/LogicaCreazioneHackathon`: **director** del pattern Builder.
- `oRControl/LogicaStaffHackathon`: aggiunta di Mentori dopo la creazione.
- `oRControl/LogicaAvanzamentoHackathon`: **contesto** del pattern State.
- `oREntity/`: vuoto; i dati dell'hackathon stanno nel package di componente `hackathon`.

## Pattern Builder: *Crea hackathon*

| Ruolo | Classe |
|---|---|
| Prodotto | `hackathon.hEntity.NuovoHackathon` (immutabile, costruttore privato) |
| Builder | `NuovoHackathon.Builder` |
| Director | `LogicaCreazioneHackathon.costruisci(...)` |
| Client | `OrganizzatoreBoundary` |

Flusso:
1. la Boundary controlla l'id e il formato delle mail di Giudice e Mentori;
2. il Control verifica che l'utente sia un Organizzatore;
3. per ogni mail dello staff verifica che l'utente esista e sia **libero**: classe Registrato, quindi senza team e senza altri incarichi;
4. il director guida il Builder passo per passo;
5. `build()` controlla tutti i campi insieme e riporta **tutti** gli errori in un solo messaggio;
6. il Control controlla che le iscrizioni si chiudano nel futuro;
7. in un'unica transazione: salva l'hackathon con il Giudice, assegna i Mentori (`moderatore`), cambia la classe dello staff (Registrato → Giudice `32` o Mentore `31`).

Regole controllate da `build()`:
- nome obbligatorio, massimo 150 caratteri; regolamento e luogo facoltativi;
- fine iscrizioni ≤ inizio < fine, tutte obbligatorie;
- dimensione massima del team almeno 1;
- premio in denaro obbligatorio, maggiore di zero, al massimo due decimali;
- un Giudice e almeno un Mentore; nessuno con due ruoli, Organizzatore compreso.

## Pattern State: *Avanza stato*
L'Organizzatore fa avanzare l'hackathon; le regole stanno nelle fasi (`hackathon.hControl`):

| Da | A | Condizione |
|---|---|---|
| in iscrizione | in corso | la scadenza delle iscrizioni è passata |
| in corso | in valutazione | la data di fine è passata (i team hanno avuto tutto il tempo per consegnare) |
| in valutazione | concluso | **solo** con la proclamazione del vincitore |

L'aggiornamento nel database avviene solo se lo stato è ancora quello letto: due richieste contemporanee non fanno avanzare l'hackathon due volte.

## Regole sullo staff
- Ogni account ha un solo scopo: Giudice e Mentori si scelgono tra gli utenti registrati liberi.
- Ogni Giudice e ogni Mentore è assegnato a **un solo** hackathon (indici unici in `db/iterazione2b.sql`).
- I Mentori si possono aggiungere in ogni fase tranne quella conclusa.
