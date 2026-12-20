# Package `organizzatore`

Responsabilità dell'**Organizzatore** (classe `33`): crea gli hackathon, ne sceglie lo staff e ne guida il ciclo di vita. Il suo account non nasce da un caso d'uso: viene inserito a mano nel database (vedi `db/iterazione2.sql`). Un Organizzatore gestisce solo gli hackathon che ha creato.

## Responsabilità

| Caso d'uso | Boundary | Control | Pattern | Stato |
|---|---|---|---|---|
| Crea hackathon (con Giudice e Mentori) | `creaHackathon` | `LogicaCreazioneHackathon` | Builder | ✅ |
| Aggiungi mentore | `aggiungiMentore` | `LogicaStaffHackathon` | State | ✅ |
| Avanza stato | `avanzaStato` | `LogicaAvanzamentoHackathon` | State | ✅ |
| Proclama vincitore | `proclamaVincitore` | `LogicaProclamazione` | State + Observer | ✅ |
| Visualizza segnalazioni | `visualizzaSegnalazioni` | `LogicaSegnalazioni` | – | ✅ |
| Gestisci segnalazione | `gestisciSegnalazione` | `LogicaSegnalazioni` | – | ✅ |

## Struttura
- `oRBoundary/OrganizzatoreBoundary`: punto di ingresso. Ogni metodo riceve l'id dell'utente autenticato; le mail dello staff vengono controllate e messe in minuscolo.
- `oRControl/DatiNuovoHackathon`: dati inseriti dall'Organizzatore, non ancora controllati. Sta nel Control perché è il Control a riceverli: la dipendenza va solo da Boundary a Control.
- `oRControl/LogicaCreazioneHackathon`: **director** del pattern Builder.
- `oRControl/LogicaStaffHackathon`: aggiunta di Mentori dopo la creazione.
- `oRControl/LogicaAvanzamentoHackathon`: **contesto** del pattern State.
- `oRControl/LogicaSegnalazioni`: segnalazioni ricevute dai Mentori; le segnalazioni stanno in `mentore/mEEntity`.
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

## Proclamazione del vincitore e pagamento del premio
`LogicaProclamazione.proclamaVincitore` usa due pattern:
- **State**: solo la fase *in valutazione* consente la transizione verso *concluso* (`FaseHackathon.concludi`);
- **Observer**: dopo la conclusione chiama `NotificatoreHackathon.notifica` senza sapere chi riceverà l'evento.

Condizioni, come da traccia:
- l'hackathon è in valutazione;
- **tutte** le sottomissioni sono state giudicate dal Giudice, e ce n'è almeno una;
- il team vincitore ha consegnato una sottomissione;
- il vincitore è **uno solo**: dopo la proclamazione l'hackathon è concluso.

Osservatori che reagiscono alla proclamazione:

| Osservatore | Package | Effetto |
|---|---|---|
| `NotificaPartecipanti` | `hackathon.hControl` | notifica a tutti i membri dei team iscritti |
| `NotificaVincitore` | `hackathon.hControl` | congratulazioni al team vincitore, con il premio |
| `ErogazionePremio` | `organizzatore.oRControl` | paga il premio tramite il **Sistema di Pagamento** e comunica la transazione al team |

### Sistema di Pagamento
`oRBoundary/SistemaPagamento` è l'interfaccia verso il servizio esterno (Boundary di un attore esterno). Oggi la implementa `PagamentoSimulato`, che scrive il pagamento nel log e restituisce una transazione `SIM-…`. Un servizio reale si collegherà con un adattatore che implementa la stessa interfaccia.

Tutto avviene nella stessa transazione: se un osservatore fallisce, per esempio il pagamento, la proclamazione viene annullata.

## Segnalazioni
I Mentori segnalano i team all'Organizzatore, che riceve una notifica. L'Organizzatore vede le segnalazioni dei propri hackathon, prima quelle aperte, e le segna come **gestite**: il Mentore che ha segnalato riceve una notifica. Una segnalazione si gestisce una volta sola; l'aggiornamento è condizionato allo stato aperta, quindi due richieste contemporanee non la gestiscono due volte.
