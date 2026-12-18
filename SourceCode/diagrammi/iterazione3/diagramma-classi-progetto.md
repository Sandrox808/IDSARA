# HackHub, iterazione 3: diagramma delle classi di progetto

Codice dell'**iterazione 3**:

- pattern **Observer**: comunicazione dei cambi di stato e della proclamazione;
- *Proclama vincitore* (State + Observer) e pagamento del premio tramite il Sistema di Pagamento;
- *Valuta sottomissione* del Giudice;
- consultazioni comuni dello staff;
- *Visualizza notifiche* per l'utente registrato.

Notazione: `+` pubblico, `-` privato (metodi `@supporto`), `$` statico,
`..>` dipendenza iniettata dal costruttore o usata, `..|>` implementazione di un'interfaccia.

---

## 1. Pattern Observer

```mermaid
classDiagram
    direction TB

    class NotificatoreHackathon {
        <<Subject>>
        -List~OsservatoreHackathon~ osservatori
        +NotificatoreHackathon(List~OsservatoreHackathon~ osservatoriIniziali)
        +registra(OsservatoreHackathon osservatore) void
        +rimuovi(OsservatoreHackathon osservatore) void
        +notifica(EventoHackathon evento) void
        +osservatori() List~OsservatoreHackathon~
    }
    class OsservatoreHackathon {
        <<interface - Observer>>
        +aggiorna(EventoHackathon evento) void
    }
    class EventoHackathon {
        <<record>>
        +Tipo tipo
        +int idHackathon
        +String nomeHackathon
        +StatoHackathon stato
        +Integer idTeamVincitore
        +String nomeTeamVincitore
        +BigDecimal premio
        +cambioStato(HackathonPubblicoRecord h, StatoHackathon nuovo)$ EventoHackathon
        +vincitoreProclamato(HackathonPubblicoRecord h, int idTeam, String nomeTeam)$ EventoHackathon
    }
    class Tipo {
        <<enumeration>>
        CAMBIO_STATO
        VINCITORE_PROCLAMATO
    }
    class NotificaPartecipanti {
        <<ConcreteObserver>>
        -NotificaDao notificaDao
        +aggiorna(EventoHackathon evento) void
        ~messaggio(EventoHackathon evento)$ String
        -descrizione(StatoHackathon stato)$ String
    }
    class NotificaVincitore {
        <<ConcreteObserver>>
        -NotificaDao notificaDao
        +aggiorna(EventoHackathon evento) void
    }
    class ErogazionePremio {
        <<ConcreteObserver>>
        -SistemaPagamento sistemaPagamento
        -NotificaDao notificaDao
        +aggiorna(EventoHackathon evento) void
    }
    class SistemaPagamento {
        <<interface - boundary esterna>>
        +erogaPremio(int idTeam, String nomeTeam, BigDecimal importo, String causale) String
    }
    class PagamentoSimulato {
        <<boundary>>
        +erogaPremio(int idTeam, String nomeTeam, BigDecimal importo, String causale) String
    }
    class NotificaDao {
        <<entity>>
        +notificaMembriIscritti(int idHackathon, String messaggio) int
        +notificaMembriTeam(int idTeam, int idHackathon, String messaggio) int
    }
    class LogicaAvanzamentoHackathon {
        <<control>>
        -NotificatoreHackathon notificatore
        +avanzaStato(int idOrganizzatore, int idHackathon) StatoHackathon
    }
    class LogicaProclamazione {
        <<control>>
        -NotificatoreHackathon notificatore
        +proclamaVincitore(int idOrganizzatore, int idHackathon, int idTeam) TeamRecord
    }

    NotificatoreHackathon o-- OsservatoreHackathon : osservatori
    NotificatoreHackathon ..> EventoHackathon : passa
    EventoHackathon *-- Tipo
    NotificaPartecipanti ..|> OsservatoreHackathon
    NotificaVincitore ..|> OsservatoreHackathon
    ErogazionePremio ..|> OsservatoreHackathon
    PagamentoSimulato ..|> SistemaPagamento
    NotificaPartecipanti ..> NotificaDao
    NotificaVincitore ..> NotificaDao
    ErogazionePremio ..> NotificaDao
    ErogazionePremio ..> SistemaPagamento
    LogicaAvanzamentoHackathon ..> NotificatoreHackathon : CAMBIO_STATO
    LogicaProclamazione ..> NotificatoreHackathon : VINCITORE_PROCLAMATO
```

| Ruolo nel pattern | Classe | Package |
|---|---|---|
| Subject | `NotificatoreHackathon` | `hackathon.hControl` |
| Observer | `OsservatoreHackathon` | `hackathon.hControl` |
| ConcreteObserver | `NotificaPartecipanti`, `NotificaVincitore` | `hackathon.hControl` |
| ConcreteObserver | `ErogazionePremio` | `organizzatore.oRControl` |
| Stato comunicato | `EventoHackathon` | `hackathon.hControl` |
| Chi genera eventi | `LogicaAvanzamentoHackathon`, `LogicaProclamazione` | `organizzatore.oRControl` |

---

## 2. Proclamazione del vincitore e valutazione

```mermaid
classDiagram
    direction TB

    class OrganizzatoreBoundary {
        <<boundary>>
        +creaHackathon(int idUtente, DatiNuovoHackathon dati) HackathonPubblicoRecord
        +aggiungiMentore(int idUtente, int idHackathon, String mailMentore) UtenteInfoPubblicheRecord
        +avanzaStato(int idUtente, int idHackathon) StatoHackathon
        +proclamaVincitore(int idUtente, int idHackathon, int idTeam) TeamRecord
    }
    class LogicaProclamazione {
        <<control>>
        -VerificaRuolo verificaRuolo
        -HackathonDao hackathonDao
        -SottomissioneDao sottomissioneDao
        -TeamDao teamDao
        -NotificatoreHackathon notificatore
        +proclamaVincitore(int idOrganizzatore, int idHackathon, int idTeam) TeamRecord
        -verificaTutteValutate(int idHackathon) void
    }
    class GiudiceBoundary {
        <<boundary>>
        -LogicaConsultazioneStaff logicaConsultazioneStaff
        -LogicaValutazione logicaValutazione
        +visualizzaSottomissioni(int idUtente, int idHackathon) List~SottomissioneRecord~
        +valutaSottomissione(int idUtente, int idHackathon, int idTeam, int voto, String giudizio) void
    }
    class LogicaValutazione {
        <<control>>
        -VerificaRuolo verificaRuolo
        -HackathonDao hackathonDao
        -SottomissioneDao sottomissioneDao
        +valutaSottomissione(int idGiudice, int idHackathon, int idTeam, int voto, String giudizio) void
    }
    class FaseHackathon {
        <<State>>
        +verificaValutazione() void
        +concludi() FaseHackathon
    }
    class SottomissioneDao {
        <<entity>>
        +trova(int idTeam, int idHackathon) Optional~SottomissioneRecord~
        +elencaPerHackathon(int idHackathon) List~SottomissioneRecord~
        +valuta(int idTeam, int idHackathon, int voto, String giudizio) int
        +contaValutazioni(int idHackathon) ConteggioValutazioni
    }
    class ConteggioValutazioni {
        <<record>>
        +int totali
        +int daValutare
    }
    class SottomissioneRecord {
        <<record>>
        +int idTeam
        +int idHackathon
        +String contenuto
        +Integer voto
        +String giudizio
        +OffsetDateTime dataUltimaModifica
    }
    class HackathonDao {
        <<entity>>
        +trovaGiudice(int idHackathon) Optional~Integer~
        +eStaff(int idUtente, int idHackathon) boolean
        +elencaPerStaff(int idUtente) List~HackathonPubblicoRecord~
        +concludi(int idHackathon, int idTeam) boolean
    }

    OrganizzatoreBoundary ..> LogicaProclamazione
    LogicaProclamazione ..> FaseHackathon : concludi()
    LogicaProclamazione ..> SottomissioneDao
    LogicaProclamazione ..> HackathonDao
    GiudiceBoundary ..> LogicaValutazione
    LogicaValutazione ..> FaseHackathon : verificaValutazione()
    LogicaValutazione ..> SottomissioneDao
    SottomissioneDao *-- ConteggioValutazioni
    SottomissioneDao ..> SottomissioneRecord : crea
```

---

## 3. Staff, notifiche e controlli sui ruoli

```mermaid
classDiagram
    direction LR

    class MembroDelloStaffBoundary {
        <<boundary>>
        -LogicaConsultazioneHackathon logicaConsultazioneHackathon
        -LogicaConsultazioneStaff logicaConsultazioneStaff
        +elencaHackathon() List~HackathonPubblicoRecord~
        +visualizzaHackathonAssegnati(int idUtente) List~HackathonPubblicoRecord~
        +visualizzaSottomissioni(int idUtente, int idHackathon) List~SottomissioneRecord~
    }
    class LogicaConsultazioneStaff {
        <<control>>
        -VerificaRuolo verificaRuolo
        -HackathonDao hackathonDao
        -SottomissioneDao sottomissioneDao
        +visualizzaHackathonAssegnati(int idUtente) List~HackathonPubblicoRecord~
        +visualizzaSottomissioni(int idUtente, int idHackathon) List~SottomissioneRecord~
    }
    class UtenteRegistratoBoundary {
        <<boundary>>
        +visualizzaNotifiche(int idUtente) List~NotificaRecord~
    }
    class LogicaNotifiche {
        <<control>>
        -VerificaRuolo verificaRuolo
        -NotificaDao notificaDao
        +visualizzaNotifiche(int idUtente) List~NotificaRecord~
    }
    class NotificaDao {
        <<entity>>
        -JdbcClient jdbc
        +notificaMembriIscritti(int idHackathon, String messaggio) int
        +notificaMembriTeam(int idTeam, int idHackathon, String messaggio) int
        +elencaPerDestinatario(int idUtente) List~NotificaRecord~
        +segnaComeLette(int idUtente) void
    }
    class NotificaRecord {
        <<record>>
        +int id
        +Integer idHackathon
        +String messaggio
        +boolean letta
        +OffsetDateTime dataCreazione
    }
    class VerificaRuolo {
        <<control>>
        +richiediStaff(int idUtente) UtenteRecord
        +richiediStaffDelHackathon(int idUtente, int idHackathon) void
        +richiediGiudiceDelHackathon(int idUtente, int idHackathon) void
    }
    class ClasseUtente {
        <<enumeration>>
        +isStaff() boolean
    }
    class ValidazioneInput {
        <<utility>>
        +LUNGHEZZA_GIUDIZIO$ int = 2000
        +VOTO_MINIMO$ int = 0
        +VOTO_MASSIMO$ int = 10
        +richiediVoto(int voto)$ int
    }

    MembroDelloStaffBoundary ..> LogicaConsultazioneStaff
    LogicaConsultazioneStaff ..> VerificaRuolo
    UtenteRegistratoBoundary ..> LogicaNotifiche
    LogicaNotifiche ..> NotificaDao
    NotificaDao ..> NotificaRecord : crea
    VerificaRuolo ..> ClasseUtente
```

Nessuna modifica allo schema del database in questa iterazione: le tabelle `notifica` e la colonna
`sottomissione.giudizio` sono state create da `db/iterazione2.sql`.
