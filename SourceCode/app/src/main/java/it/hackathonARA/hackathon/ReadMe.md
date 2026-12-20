# Package `hackathon`

Package di **componente**: contiene i dati e la logica dell'hackathon, l'oggetto centrale del dominio. È usato da tutti gli attori: il Visitatore e i membri dei team lo consultano, lo staff lo gestisce.

## Struttura

| Sottopackage | Stereotipo | Contenuto |
|---|---|---|
| `hEntity/` | Entity | `HackathonDao`, `ModeratoreDao`, `HackathonPubblicoRecord`, `HackathonDettaglioRecord`, `StatoHackathon`, `NuovoHackathon` (+ `Builder`) |
| `hControl/` | Control | `FaseHackathon` e le quattro fasi concrete (pattern State); `NotificatoreHackathon`, `OsservatoreHackathon`, `EventoHackathon` e due osservatori (pattern Observer) |

## Dati
- `HackathonPubblicoRecord`: informazioni visibili a tutti (nome, stato, date, luogo, premio in euro, dimensione massima del team).
- `HackathonDettaglioRecord`: aggiunge regolamento, giudice, mentori e team vincitore; è riservato agli utenti registrati.
- `StatoHackathon`: valore salvato nel database, `IN_ISCRIZIONE → IN_CORSO → IN_VALUTAZIONE → CONCLUSO`.
- `NuovoHackathon`: hackathon da salvare, costruito con il **Builder** (vedi il README di `organizzatore`).
- `ModeratoreDao`: assegnazione dei Mentori (tabella `moderatore`); il Giudice ha la colonna `hackathon.giudice`.

## Pattern State
`FaseHackathon` è lo stato astratto; `FaseIscrizione`, `FaseInCorso`, `FaseValutazione`, `FaseConclusa` sono gli stati concreti. Si ottiene la fase dallo stato salvato con `FaseHackathon.di(stato)`.

Ogni operazione è **vietata per impostazione predefinita** e ogni fase consente solo le sue:

| Fase | Iscrizione | Consegna | Supporto | Valutazione | Nuovi mentori e segnalazioni | Avanza a |
|---|---|---|---|---|---|---|
| in iscrizione | fino alla scadenza | – | – | – | ✔ | in corso, dopo la scadenza iscrizioni |
| in corso | – | fino alla data di fine | ✔ | – | ✔ | in valutazione, dopo la data di fine |
| in valutazione | – | – | – | ✔ | ✔ | concluso, solo con la proclamazione |
| conclusa | – | – | – | – | – | – |

Chi usa le fasi:
- `LogicaIscrizioneHackathon` e `LogicaSottomissione` (membro del team) chiedono alla fase se iscrizione e consegna sono consentite, invece di confrontare lo stato a mano;
- `LogicaAvanzamentoHackathon` (organizzatore) è il **contesto**: delega la transizione alla fase corrente;
- `LogicaStaffHackathon` (organizzatore) chiede se si possono aggiungere Mentori;
- `LogicaRichiestaSupporto` (membro del team) e `LogicaSupporto` (mentore) chiedono se il supporto è consentito;
- `LogicaSegnalazione` (mentore) chiede se si può segnalare un team;
- `LogicaValutazione` (giudice) e `LogicaProclamazione` (organizzatore) chiedono se si può valutare o concludere.

Le fasi non hanno dati propri: ne esiste un'istanza sola per stato. La classe astratta è `sealed`, quindi le fasi possibili sono esattamente quattro.

## Pattern

| Pattern | Stato | Classi |
|---|---|---|
| **Builder** | ✅ | `NuovoHackathon`, `NuovoHackathon.Builder`; director in `organizzatore` |
| **State** | ✅ | `FaseHackathon` e sottoclassi; contesto in `organizzatore` |
| **Observer** | ✅ | `NotificatoreHackathon` (soggetto), `OsservatoreHackathon`, `EventoHackathon`, osservatori `NotificaPartecipanti`, `NotificaVincitore` e `organizzatore.ErogazionePremio` |

## Pattern Observer
Comunica gli aggiornamenti dell'hackathon a chi è interessato, senza che chi genera l'aggiornamento conosca i destinatari.

| Ruolo | Classe |
|---|---|
| Subject | `NotificatoreHackathon`: `registra`, `rimuovi`, `notifica` |
| Observer | `OsservatoreHackathon.aggiorna(EventoHackathon)` |
| ConcreteObserver | `NotificaPartecipanti`, `NotificaVincitore`, `organizzatore.oRControl.ErogazionePremio` |
| Dato dell'evento | `EventoHackathon` (`CAMBIO_STATO` o `VINCITORE_PROCLAMATO`) |

Chi genera eventi:
- `LogicaAvanzamentoHackathon` → `CAMBIO_STATO` dopo ogni avanzamento;
- `LogicaProclamazione` → `VINCITORE_PROCLAMATO` dopo la proclamazione.

All'avvio Spring passa al costruttore del soggetto tutti i bean che implementano `OsservatoreHackathon`: aggiungere una reazione nuova, per esempio una mail, vuol dire scrivere un nuovo osservatore senza modificare altro.

Le notifiche si salvano nella tabella `notifica`, perché la CLI non riceve messaggi in tempo reale: l'utente le legge con *Visualizza notifiche* (`utenteRegistrato`).
