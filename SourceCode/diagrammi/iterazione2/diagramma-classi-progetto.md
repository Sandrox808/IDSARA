# HackHub, iterazione 2: diagramma delle classi di progetto

Codice alla **chiusura dell'iterazione 2**:

- rifattorizzazione dei package: entity nei package di componente `hackathon`, `team` e `sottomissione`;
- pattern **Builder**: *Crea hackathon* con premio in denaro, Giudice e Mentori;
- pattern **State**: ciclo di vita dell'hackathon e *Avanza stato*;
- *Aggiungi mentore*;
- le classi di logica del Membro del Team usano lo State invece di confrontare lo stato a mano.

Notazione: `+` pubblico, `-` privato (metodi `@supporto`), `~` visibile nel package, `$` statico,
`..>` dipendenza iniettata dal costruttore o usata.

---

## 1. Organizzazione dei package

```mermaid
classDiagram
    direction LR

    namespace condiviso {
        class VerificaRuolo
        class ValidazioneInput
        class ClasseUtente
    }
    namespace hackathon_hEntity {
        class HackathonDao
        class ModeratoreDao
        class NuovoHackathon
        class HackathonPubblicoRecord
        class StatoHackathon
    }
    namespace hackathon_hControl {
        class FaseHackathon
    }
    namespace organizzatore {
        class OrganizzatoreBoundary
        class LogicaCreazioneHackathon
        class LogicaStaffHackathon
        class LogicaAvanzamentoHackathon
        class DatiNuovoHackathon
    }
    namespace membroDelTeam {
        class LogicaIscrizioneHackathon
        class LogicaSottomissione
    }
    namespace utenteRegistrato_uREntity {
        class UtenteDao
    }

    OrganizzatoreBoundary ..> LogicaCreazioneHackathon
    OrganizzatoreBoundary ..> LogicaStaffHackathon
    OrganizzatoreBoundary ..> LogicaAvanzamentoHackathon
    LogicaCreazioneHackathon ..> NuovoHackathon : Builder
    LogicaCreazioneHackathon ..> HackathonDao
    LogicaCreazioneHackathon ..> ModeratoreDao
    LogicaCreazioneHackathon ..> UtenteDao
    LogicaStaffHackathon ..> FaseHackathon : State
    LogicaStaffHackathon ..> ModeratoreDao
    LogicaAvanzamentoHackathon ..> FaseHackathon : State
    LogicaAvanzamentoHackathon ..> HackathonDao
    LogicaIscrizioneHackathon ..> FaseHackathon : State
    LogicaSottomissione ..> FaseHackathon : State
    LogicaCreazioneHackathon ..> VerificaRuolo
    LogicaStaffHackathon ..> VerificaRuolo
    LogicaAvanzamentoHackathon ..> VerificaRuolo
    VerificaRuolo ..> HackathonDao
    VerificaRuolo ..> UtenteDao
```

---

## 2. Pattern Builder: *Crea hackathon*

```mermaid
classDiagram
    direction TB

    class OrganizzatoreBoundary {
        <<boundary - client>>
        -LogicaCreazioneHackathon logicaCreazione
        -LogicaStaffHackathon logicaStaff
        -LogicaAvanzamentoHackathon logicaAvanzamento
        +creaHackathon(int idUtente, DatiNuovoHackathon dati) HackathonPubblicoRecord
        +aggiungiMentore(int idUtente, int idHackathon, String mailMentore) UtenteInfoPubblicheRecord
        +avanzaStato(int idUtente, int idHackathon) StatoHackathon
    }

    class DatiNuovoHackathon {
        <<record>>
        +String nome
        +String regolamento
        +OffsetDateTime dataFineIscrizione
        +OffsetDateTime dataInizio
        +OffsetDateTime dataFine
        +String luogo
        +BigDecimal premio
        +int dimensioneTeamMassima
        +String mailGiudice
        +List~String~ mailMentori
    }

    class LogicaCreazioneHackathon {
        <<control - director>>
        -VerificaRuolo verificaRuolo
        -HackathonDao hackathonDao
        -ModeratoreDao moderatoreDao
        -UtenteDao utenteDao
        -Clock orologio
        +creaHackathon(int idOrganizzatore, DatiNuovoHackathon dati) HackathonPubblicoRecord
        -costruisci(int idOrganizzatore, DatiNuovoHackathon dati, int idGiudice, List~Integer~ idMentori) NuovoHackathon
        -idCandidato(String mail) int
        -verificaIscrizioniFuture(NuovoHackathon hackathon) void
    }

    class NuovoHackathon {
        <<entity - prodotto>>
        -PREMIO_MASSIMO$ BigDecimal
        -int idOrganizzatore
        -String nome
        -String regolamento
        -OffsetDateTime dataFineIscrizione
        -OffsetDateTime dataInizio
        -OffsetDateTime dataFine
        -String luogo
        -BigDecimal premio
        -int dimensioneTeamMassima
        -int idGiudice
        -List~Integer~ idMentori
        -NuovoHackathon(Builder builder)
        +builder()$ Builder
        +comeRecordPubblico(int id) HackathonPubblicoRecord
        +idOrganizzatore() int
        +nome() String
        +regolamento() String
        +dataFineIscrizione() OffsetDateTime
        +dataInizio() OffsetDateTime
        +dataFine() OffsetDateTime
        +luogo() String
        +premio() BigDecimal
        +dimensioneTeamMassima() int
        +idGiudice() int
        +idMentori() List~Integer~
    }

    class Builder {
        <<entity - builder>>
        -int idOrganizzatore
        -String nome
        -String regolamento
        -OffsetDateTime dataFineIscrizione
        -OffsetDateTime dataInizio
        -OffsetDateTime dataFine
        -String luogo
        -BigDecimal premio
        -int dimensioneTeamMassima
        -int idGiudice
        -Set~Integer~ idMentori
        -Builder()
        +organizzatore(int idOrganizzatore) Builder
        +nome(String nome) Builder
        +regolamento(String regolamento) Builder
        +fineIscrizioni(OffsetDateTime data) Builder
        +periodo(OffsetDateTime inizio, OffsetDateTime fine) Builder
        +dimensioneTeamMassima(int dimensione) Builder
        +luogo(String luogo) Builder
        +premio(BigDecimal premio) Builder
        +giudice(int idGiudice) Builder
        +mentore(int idMentore) Builder
        +mentori(Collection~Integer~ idMentori) Builder
        +build() NuovoHackathon
        -controllaDate(List~String~ errori) void
        -controllaPremio(List~String~ errori) void
        -controllaStaff(List~String~ errori) void
        -testoObbligatorio(String valore, String campo, int max, List~String~ errori)$ String
        -testoFacoltativo(String valore, String campo, int max, List~String~ errori)$ String
    }

    class HackathonDao {
        <<entity>>
        +inserisci(NuovoHackathon hackathon) int
    }
    class ModeratoreDao {
        <<entity>>
        +inserisci(int idMentore, int idHackathon) void
    }
    class VerificaRuolo {
        <<control>>
        +richiediCandidatoStaff(String mail) UtenteRecord
    }
    class DatiNonValidiException

    OrganizzatoreBoundary ..> LogicaCreazioneHackathon
    OrganizzatoreBoundary ..> DatiNuovoHackathon
    LogicaCreazioneHackathon ..> DatiNuovoHackathon : legge
    LogicaCreazioneHackathon ..> VerificaRuolo : staff libero
    LogicaCreazioneHackathon ..> Builder : guida i passi
    LogicaCreazioneHackathon ..> HackathonDao
    LogicaCreazioneHackathon ..> ModeratoreDao
    NuovoHackathon *-- Builder : classe interna statica
    Builder ..> NuovoHackathon : crea
    Builder ..> DatiNonValidiException : lancia
    HackathonDao ..> NuovoHackathon : salva
```

| Ruolo nel pattern | Classe |
|---|---|
| Prodotto | `NuovoHackathon`, immutabile con costruttore privato |
| Builder | `NuovoHackathon.Builder`: metodi concatenabili, controlli in `build()` |
| Director | `LogicaCreazioneHackathon.costruisci(...)` |
| Client | `OrganizzatoreBoundary` |

---

## 3. Pattern State: ciclo di vita dell'hackathon

```mermaid
classDiagram
    direction TB

    class FaseHackathon {
        <<abstract sealed - State>>
        -ISCRIZIONE$ FaseHackathon
        -IN_CORSO$ FaseHackathon
        -VALUTAZIONE$ FaseHackathon
        -CONCLUSA$ FaseHackathon
        ~FaseHackathon()
        +di(StatoHackathon stato)$ FaseHackathon
        +stato()* StatoHackathon
        +verificaIscrizione(HackathonPubblicoRecord h, OffsetDateTime adesso) void
        +verificaConsegna(HackathonPubblicoRecord h, OffsetDateTime adesso) void
        +verificaValutazione() void
        +verificaAggiuntaMentore() void
        +avanza(HackathonPubblicoRecord h, OffsetDateTime adesso) FaseHackathon
        +concludi() FaseHackathon
        ~vietata(String motivo) OperazioneNonConsentitaException
    }
    class FaseIscrizione {
        <<ConcreteState>>
        +stato() StatoHackathon
        +verificaIscrizione(HackathonPubblicoRecord h, OffsetDateTime adesso) void
        +avanza(HackathonPubblicoRecord h, OffsetDateTime adesso) FaseHackathon
    }
    class FaseInCorso {
        <<ConcreteState>>
        +stato() StatoHackathon
        +verificaConsegna(HackathonPubblicoRecord h, OffsetDateTime adesso) void
        +avanza(HackathonPubblicoRecord h, OffsetDateTime adesso) FaseHackathon
    }
    class FaseValutazione {
        <<ConcreteState>>
        +stato() StatoHackathon
        +verificaValutazione() void
        +avanza(HackathonPubblicoRecord h, OffsetDateTime adesso) FaseHackathon
        +concludi() FaseHackathon
    }
    class FaseConclusa {
        <<ConcreteState>>
        +stato() StatoHackathon
        +verificaAggiuntaMentore() void
    }

    class LogicaAvanzamentoHackathon {
        <<control - Context>>
        -VerificaRuolo verificaRuolo
        -HackathonDao hackathonDao
        -Clock orologio
        +avanzaStato(int idOrganizzatore, int idHackathon) StatoHackathon
    }
    class LogicaStaffHackathon {
        <<control>>
        -VerificaRuolo verificaRuolo
        -HackathonDao hackathonDao
        -ModeratoreDao moderatoreDao
        -UtenteDao utenteDao
        +aggiungiMentore(int idOrganizzatore, int idHackathon, String mailMentore) UtenteInfoPubblicheRecord
    }
    class LogicaIscrizioneHackathon {
        <<control>>
        -verificaIscrizioniAperte(HackathonPubblicoRecord h) void
    }
    class LogicaSottomissione {
        <<control>>
        -verificaConsegnaAperta(int idHackathon) void
    }
    class StatoHackathon {
        <<enumeration>>
        IN_ISCRIZIONE
        IN_CORSO
        IN_VALUTAZIONE
        CONCLUSO
    }
    class HackathonDao {
        <<entity>>
        +trovaOrganizzatore(int idHackathon) Optional~Integer~
        +aggiornaStato(int idHackathon, StatoHackathon da, StatoHackathon a) boolean
    }

    FaseHackathon <|-- FaseIscrizione
    FaseHackathon <|-- FaseInCorso
    FaseHackathon <|-- FaseValutazione
    FaseHackathon <|-- FaseConclusa
    FaseHackathon ..> StatoHackathon : salvato come
    LogicaAvanzamentoHackathon ..> FaseHackathon : delega la transizione
    LogicaAvanzamentoHackathon ..> HackathonDao
    LogicaStaffHackathon ..> FaseHackathon
    LogicaIscrizioneHackathon ..> FaseHackathon
    LogicaSottomissione ..> FaseHackathon
```

| Ruolo nel pattern | Classe |
|---|---|
| State | `FaseHackathon` (astratta, `sealed`; ogni operazione vietata per impostazione predefinita) |
| ConcreteState | `FaseIscrizione`, `FaseInCorso`, `FaseValutazione`, `FaseConclusa` |
| Context | `LogicaAvanzamentoHackathon`; usano le fasi anche `LogicaStaffHackathon`, `LogicaIscrizioneHackathon`, `LogicaSottomissione` |

Lo stato si salva come `StatoHackathon`; la fase si ricava con `FaseHackathon.di(stato)`.
`aggiornaStato` aggiorna la riga solo se lo stato è ancora quello letto, così due richieste
contemporanee non fanno avanzare l'hackathon due volte.

---

## 4. Altre modifiche

```mermaid
classDiagram
    direction LR

    class VerificaRuolo {
        <<control>>
        -UtenteDao utenteDao
        -TeamDao teamDao
        -HackathonDao hackathonDao
        +richiediUtente(int idUtente) UtenteRecord
        +richiediClasse(int idUtente, ClasseUtente classe, String messaggio) UtenteRecord
        +richiediTeamDelMembro(int idUtente) int
        +richiediCandidatoStaff(String mail) UtenteRecord
        +richiediOrganizzatoreDelHackathon(int idUtente, int idHackathon) void
    }
    class ModeratoreDao {
        <<entity>>
        -JdbcClient jdbc
        +inserisci(int idMentore, int idHackathon) void
        +esiste(int idUtente, int idHackathon) boolean
    }
    class HackathonPubblicoRecord {
        <<record>>
        +BigDecimal premio
    }
    class ValidazioneInput {
        <<utility>>
        +LUNGHEZZA_CAMPO_HACKATHON$ int = 150
        +LUNGHEZZA_REGOLAMENTO$ int = 20000
    }
```

- `HackathonPubblicoRecord.premio` passa da `String` a `BigDecimal` (importo in euro).
- Database: `db/iterazione2.sql` (organizzatore, giudizio, tabelle di supporto, notifiche) e
  `db/iterazione2b.sql` (premio numerico, giudice obbligatorio, staff su un solo hackathon).
