# HackHub, iterazione 1: diagramma delle classi di progetto

Il diagramma di progetto descrive **il codice dell'iterazione 1** così com'è scritto
(package `it.hackathonARA`). A differenza dell'analisi:

- gli attributi e i parametri hanno il tipo Java;
- la visibilità è indicata: `+` pubblico, `-` privato (metodi `@supporto`), `$` statico;
- compaiono le classi tecniche: DAO (accesso JDBC con `JdbcClient`), record, enum, eccezioni;
- le frecce tratteggiate `..>` sono dipendenze iniettate dal costruttore (Spring).

Per leggibilità il diagramma è diviso per package. Le classi di altri package
compaiono solo con il nome.

---

## 1. Vista d'insieme dei livelli BCE

```mermaid
classDiagram
    direction LR

    namespace utenteVisitatore {
        class UtenteVisitatoreBoundary
        class LogicaRegistrazione
        class LogicaAccesso
        class LogicaConsultazioneHackathon
    }
    namespace utenteRegistrato {
        class UtenteRegistratoBoundary
        class LogicaTeam
        class LogicaInviti
        class LogicaHackathonUtente
        class UtenteDao
        class InvitoDao
    }
    namespace membroDelTeam {
        class MembroDelTeamBoundary
        class LogicaIscrizioneHackathon
        class LogicaSottomissione
        class LogicaMioTeam
        class TeamDao
        class IscrizioneDao
        class SottomissioneDao
    }
    namespace condiviso {
        class VerificaRuolo
        class HackathonDao
    }

    UtenteVisitatoreBoundary ..> LogicaRegistrazione
    UtenteVisitatoreBoundary ..> LogicaAccesso
    UtenteVisitatoreBoundary ..> LogicaConsultazioneHackathon
    UtenteRegistratoBoundary ..> LogicaTeam
    UtenteRegistratoBoundary ..> LogicaInviti
    UtenteRegistratoBoundary ..> LogicaHackathonUtente
    MembroDelTeamBoundary ..> LogicaConsultazioneHackathon
    MembroDelTeamBoundary ..> LogicaIscrizioneHackathon
    MembroDelTeamBoundary ..> LogicaSottomissione
    MembroDelTeamBoundary ..> LogicaMioTeam

    LogicaRegistrazione ..> UtenteDao
    LogicaAccesso ..> UtenteDao
    LogicaConsultazioneHackathon ..> HackathonDao
    LogicaTeam ..> VerificaRuolo
    LogicaTeam ..> TeamDao
    LogicaTeam ..> UtenteDao
    LogicaTeam ..> InvitoDao
    LogicaInviti ..> VerificaRuolo
    LogicaInviti ..> UtenteDao
    LogicaInviti ..> TeamDao
    LogicaInviti ..> InvitoDao
    LogicaInviti ..> IscrizioneDao
    LogicaHackathonUtente ..> VerificaRuolo
    LogicaHackathonUtente ..> HackathonDao
    LogicaIscrizioneHackathon ..> VerificaRuolo
    LogicaIscrizioneHackathon ..> HackathonDao
    LogicaIscrizioneHackathon ..> IscrizioneDao
    LogicaIscrizioneHackathon ..> TeamDao
    LogicaSottomissione ..> VerificaRuolo
    LogicaSottomissione ..> HackathonDao
    LogicaSottomissione ..> IscrizioneDao
    LogicaSottomissione ..> SottomissioneDao
    LogicaMioTeam ..> VerificaRuolo
    LogicaMioTeam ..> TeamDao
    VerificaRuolo ..> UtenteDao
    VerificaRuolo ..> TeamDao
```

---

## 2. Package `condiviso`

```mermaid
classDiagram
    direction TB

    class Main {
        <<SpringBootApplication>>
        +Main()
        +main(String[] args)$ void
        +orologio() Clock
    }

    class ClasseUtente {
        <<enumeration>>
        VISITATORE = 0
        REGISTRATO = 10
        MEMBRO_DEL_TEAM = 20
        MENTORE = 31
        GIUDICE = 32
        ORGANIZZATORE = 33
        -int codice
        +codice() int
        +daCodice(int codice)$ ClasseUtente
    }

    class ValidazioneInput {
        <<utility>>
        +LUNGHEZZA_NOME$ int = 100
        +LUNGHEZZA_MAIL_PASSWORD$ int = 255
        +LUNGHEZZA_SOTTOMISSIONE$ int = 10000
        -ValidazioneInput()
        +richiediTesto(String valore, String nomeCampo, int lunghezzaMassima)$ String
        +richiediMail(String mail)$ String
        +richiediNuovaPassword(String password)$ String
        +richiediPassword(String password)$ String
        +richiediId(int id, String nomeCampo)$ int
    }

    class VerificaRuolo {
        <<control>>
        -UtenteDao utenteDao
        -TeamDao teamDao
        +richiediUtente(int idUtente) UtenteRecord
        +richiediClasse(int idUtente, ClasseUtente classeRichiesta, String messaggio) UtenteRecord
        +richiediTeamDelMembro(int idUtente) int
    }

    class StatoHackathon {
        <<enumeration>>
        IN_ISCRIZIONE
        IN_CORSO
        IN_VALUTAZIONE
        CONCLUSO
    }

    class HackathonPubblicoRecord {
        <<record>>
        +int id
        +String nome
        +StatoHackathon stato
        +OffsetDateTime dataInizio
        +OffsetDateTime dataFineIscrizione
        +OffsetDateTime dataFine
        +String luogo
        +String premio
        +int dimensioneTeamMassima
    }

    class HackathonDettaglioRecord {
        <<record>>
        +HackathonPubblicoRecord informazioniPubbliche
        +String regolamento
        +String giudice
        +List~String~ mentori
        +String teamVincitore
    }

    class HackathonDao {
        <<entity>>
        -JdbcClient jdbc
        +elencaTutti() List~HackathonPubblicoRecord~
        +trovaPerId(int idHackathon) Optional~HackathonPubblicoRecord~
        +trovaDettaglio(int idHackathon) Optional~HackathonDettaglioRecord~
        +elencaPerTeam(int idTeam) List~HackathonPubblicoRecord~
        -elencaNomiMentori(int idHackathon) List~String~
    }

    class HackHubException {
        <<abstract>>
    }
    class DatiNonValidiException
    class CredenzialiNonValideException
    class RisorsaNonTrovataException
    class OperazioneNonConsentitaException

    RuntimeException <|-- HackHubException
    HackHubException <|-- DatiNonValidiException
    HackHubException <|-- CredenzialiNonValideException
    HackHubException <|-- RisorsaNonTrovataException
    HackHubException <|-- OperazioneNonConsentitaException

    HackathonDao ..> HackathonPubblicoRecord : crea
    HackathonDao ..> HackathonDettaglioRecord : crea
    HackathonDettaglioRecord *-- HackathonPubblicoRecord
    HackathonPubblicoRecord --> StatoHackathon
    VerificaRuolo ..> ClasseUtente
    VerificaRuolo ..> UtenteDao
    VerificaRuolo ..> TeamDao
    VerificaRuolo ..> RisorsaNonTrovataException : lancia
    VerificaRuolo ..> OperazioneNonConsentitaException : lancia
    ValidazioneInput ..> DatiNonValidiException : lancia
```

| Eccezione | Significato | Futuro codice HTTP |
|---|---|---|
| `DatiNonValidiException` | input mancante o non valido | 400 |
| `CredenzialiNonValideException` | mail o password errate | 401 |
| `OperazioneNonConsentitaException` | ruolo sbagliato o regola violata | 403 / 409 |
| `RisorsaNonTrovataException` | id inesistente | 404 |

---

## 3. Package `utenteVisitatore`

```mermaid
classDiagram
    direction LR

    class UtenteVisitatoreBoundary {
        <<boundary>>
        -LogicaRegistrazione logicaRegistrazione
        -LogicaAccesso logicaAccesso
        -LogicaConsultazioneHackathon logicaConsultazione
        +registrati(String nome, String nomePubblico, String mail, String password) UtenteInfoPubblicheRecord
        +accedi(String mail, String password) UtenteInfoPubblicheRecord
        +elencaHackathon() List~HackathonPubblicoRecord~
        +visualizzaHackathon(int idHackathon) HackathonPubblicoRecord
    }

    class LogicaRegistrazione {
        <<control>>
        -UtenteDao utenteDao
        +registra(String nome, String nomePubblico, String mail, String password) UtenteInfoPubblicheRecord
        -mailGiaUsata() OperazioneNonConsentitaException
    }

    class LogicaAccesso {
        <<control>>
        -UtenteDao utenteDao
        +accedi(String mail, String password) UtenteInfoPubblicheRecord
        -passwordCorrisponde(String inserita, String salvata) boolean
    }

    class LogicaConsultazioneHackathon {
        <<control>>
        -HackathonDao hackathonDao
        +elencaHackathon() List~HackathonPubblicoRecord~
        +visualizzaHackathon(int idHackathon) HackathonPubblicoRecord
    }

    class UtenteDao {
        <<entity>>
    }
    class HackathonDao {
        <<entity>>
    }
    class ValidazioneInput {
        <<utility>>
    }

    UtenteVisitatoreBoundary ..> LogicaRegistrazione
    UtenteVisitatoreBoundary ..> LogicaAccesso
    UtenteVisitatoreBoundary ..> LogicaConsultazioneHackathon
    UtenteVisitatoreBoundary ..> ValidazioneInput : valida l'input
    LogicaRegistrazione ..> UtenteDao
    LogicaAccesso ..> UtenteDao
    LogicaConsultazioneHackathon ..> HackathonDao
```

---

## 4. Package `utenteRegistrato`

```mermaid
classDiagram
    direction TB

    class UtenteRegistratoBoundary {
        <<boundary>>
        -LogicaTeam logicaTeam
        -LogicaInviti logicaInviti
        -LogicaHackathonUtente logicaHackathon
        +creaTeam(int idUtente, String nomeTeam) TeamRecord
        +invitaUtente(int idUtente, String mailDestinatario) int
        +visualizzaInvitiRicevuti(int idUtente) List~InvitoRecord~
        +accettaInvito(int idUtente, int idInvito) TeamRecord
        +rifiutaInvito(int idUtente, int idInvito) void
        +visualizzaDettaglioHackathon(int idUtente, int idHackathon) HackathonDettaglioRecord
    }

    class LogicaTeam {
        <<control>>
        -VerificaRuolo verificaRuolo
        -TeamDao teamDao
        -UtenteDao utenteDao
        -InvitoDao invitoDao
        +creaTeam(int idUtente, String nomeTeam) TeamRecord
    }

    class LogicaInviti {
        <<control>>
        -VerificaRuolo verificaRuolo
        -UtenteDao utenteDao
        -TeamDao teamDao
        -InvitoDao invitoDao
        -IscrizioneDao iscrizioneDao
        +invitaUtente(int idMittente, String mailDestinatario) int
        +visualizzaInvitiRicevuti(int idUtente) List~InvitoRecord~
        +accettaInvito(int idUtente, int idInvito) TeamRecord
        +rifiutaInvito(int idUtente, int idInvito) void
        -richiediInvitoInAttesa(int idUtente, int idInvito) InvitoRecord
        -verificaSpazioNelTeam(int idTeam) void
        -invitoGiaInviato() OperazioneNonConsentitaException
    }

    class LogicaHackathonUtente {
        <<control>>
        -VerificaRuolo verificaRuolo
        -HackathonDao hackathonDao
        +visualizzaDettaglioHackathon(int idUtente, int idHackathon) HackathonDettaglioRecord
    }

    class UtenteDao {
        <<entity>>
        -JdbcClient jdbc
        +inserisci(ClasseUtente classe, String nome, String nomePubblico, String mail, String password) int
        +esisteMail(String mail) boolean
        +trovaPerMail(String mail) Optional~UtenteRecord~
        +trovaPerId(int idUtente) Optional~UtenteRecord~
        +aggiornaClasse(int idUtente, ClasseUtente classe) void
    }

    class InvitoDao {
        <<entity>>
        -JdbcClient jdbc
        +inserisci(int idTeam, int idMittente, int idDestinatario) int
        +trovaPerId(int idInvito) Optional~InvitoRecord~
        +elencaInAttesaPerDestinatario(int idDestinatario) List~InvitoRecord~
        +esisteInAttesa(int idTeam, int idDestinatario) boolean
        +aggiornaStato(int idInvito, StatoInvito stato) void
        +annullaInAttesaPerDestinatario(int idDestinatario) void
    }

    class UtenteRecord {
        <<record>>
        +int id
        +ClasseUtente classe
        +String nome
        +String nomePubblico
        +String mail
        +String password
        +informazioniPubbliche() UtenteInfoPubblicheRecord
        +toString() String
    }

    class UtenteInfoPubblicheRecord {
        <<record>>
        +int id
        +ClasseUtente classe
        +String nomePubblico
        +String mail
    }

    class InvitoRecord {
        <<record>>
        +int id
        +int idTeam
        +String nomeTeam
        +int idMittente
        +String nomeMittente
        +int idDestinatario
        +StatoInvito stato
        +OffsetDateTime dataCreazione
    }

    class StatoInvito {
        <<enumeration>>
        IN_ATTESA
        ACCETTATO
        RIFIUTATO
        ANNULLATO
    }

    class VerificaRuolo {
        <<control>>
    }
    class HackathonDao {
        <<entity>>
    }
    class TeamDao {
        <<entity>>
    }
    class IscrizioneDao {
        <<entity>>
    }

    UtenteRegistratoBoundary ..> LogicaTeam
    UtenteRegistratoBoundary ..> LogicaInviti
    UtenteRegistratoBoundary ..> LogicaHackathonUtente

    LogicaTeam ..> VerificaRuolo
    LogicaTeam ..> TeamDao
    LogicaTeam ..> UtenteDao
    LogicaTeam ..> InvitoDao
    LogicaInviti ..> VerificaRuolo
    LogicaInviti ..> UtenteDao
    LogicaInviti ..> TeamDao
    LogicaInviti ..> InvitoDao
    LogicaInviti ..> IscrizioneDao
    LogicaHackathonUtente ..> VerificaRuolo
    LogicaHackathonUtente ..> HackathonDao

    UtenteDao ..> UtenteRecord : crea
    InvitoDao ..> InvitoRecord : crea
    UtenteRecord ..> UtenteInfoPubblicheRecord : crea
    InvitoRecord --> StatoInvito
```

---

## 5. Package `membroDelTeam`

```mermaid
classDiagram
    direction TB

    class MembroDelTeamBoundary {
        <<boundary>>
        -LogicaConsultazioneHackathon logicaConsultazione
        -LogicaIscrizioneHackathon logicaIscrizione
        -LogicaSottomissione logicaSottomissione
        -LogicaMioTeam logicaMioTeam
        +visualizzaHackathon() List~HackathonPubblicoRecord~
        +visualizzaHackathonIscritti(int idUtente) List~HackathonPubblicoRecord~
        +iscriviTeam(int idUtente, int idHackathon) void
        +inviaSottomissione(int idUtente, int idHackathon, String contenuto) void
        +aggiornaSottomissione(int idUtente, int idHackathon, String contenuto) void
        +visualizzaSottomissione(int idUtente, int idHackathon) SottomissioneRecord
        +visualizzaMioTeam(int idUtente) TeamDettaglioRecord
    }

    class LogicaIscrizioneHackathon {
        <<control>>
        -VerificaRuolo verificaRuolo
        -HackathonDao hackathonDao
        -IscrizioneDao iscrizioneDao
        -TeamDao teamDao
        -Clock orologio
        +iscriviTeam(int idUtente, int idHackathon) void
        +visualizzaHackathonIscritti(int idUtente) List~HackathonPubblicoRecord~
        -verificaIscrizioniAperte(HackathonPubblicoRecord hackathon) void
        -giaIscritto() OperazioneNonConsentitaException
    }

    class LogicaSottomissione {
        <<control>>
        -VerificaRuolo verificaRuolo
        -HackathonDao hackathonDao
        -IscrizioneDao iscrizioneDao
        -SottomissioneDao sottomissioneDao
        -Clock orologio
        +inviaSottomissione(int idUtente, int idHackathon, String contenuto) void
        +aggiornaSottomissione(int idUtente, int idHackathon, String contenuto) void
        +visualizzaSottomissione(int idUtente, int idHackathon) SottomissioneRecord
        -richiediTeamIscritto(int idUtente, int idHackathon) int
        -verificaConsegnaAperta(int idHackathon) void
        -giaInviata() OperazioneNonConsentitaException
    }

    class LogicaMioTeam {
        <<control>>
        -VerificaRuolo verificaRuolo
        -TeamDao teamDao
        +visualizzaMioTeam(int idUtente) TeamDettaglioRecord
    }

    class TeamDao {
        <<entity>>
        -JdbcClient jdbc
        +inserisci(String nome) int
        +esisteNome(String nome) boolean
        +aggiungiMembro(int idTeam, int idUtente) void
        +trovaIdTeamDiUtente(int idUtente) Optional~Integer~
        +trovaPerId(int idTeam) Optional~TeamRecord~
        +elencaMembri(int idTeam) List~UtenteInfoPubblicheRecord~
        +contaMembri(int idTeam) int
    }

    class IscrizioneDao {
        <<entity>>
        -JdbcClient jdbc
        +esiste(int idTeam, int idHackathon) boolean
        +inserisci(int idTeam, int idHackathon) void
        +limiteDimensioneTeam(int idTeam) OptionalInt
    }

    class SottomissioneDao {
        <<entity>>
        -JdbcClient jdbc
        +trova(int idTeam, int idHackathon) Optional~SottomissioneRecord~
        +inserisci(int idTeam, int idHackathon, String contenuto, OffsetDateTime dataInvio) void
        +aggiorna(int idTeam, int idHackathon, String contenuto, OffsetDateTime dataModifica) int
    }

    class TeamRecord {
        <<record>>
        +int id
        +String nome
    }

    class TeamDettaglioRecord {
        <<record>>
        +int id
        +String nome
        +List~UtenteInfoPubblicheRecord~ membri
    }

    class SottomissioneRecord {
        <<record>>
        +int idTeam
        +int idHackathon
        +String contenuto
        +Integer voto
        +OffsetDateTime dataUltimaModifica
    }

    class LogicaConsultazioneHackathon {
        <<control>>
    }
    class VerificaRuolo {
        <<control>>
    }
    class HackathonDao {
        <<entity>>
    }
    class UtenteInfoPubblicheRecord {
        <<record>>
    }

    MembroDelTeamBoundary ..> LogicaConsultazioneHackathon
    MembroDelTeamBoundary ..> LogicaIscrizioneHackathon
    MembroDelTeamBoundary ..> LogicaSottomissione
    MembroDelTeamBoundary ..> LogicaMioTeam

    LogicaIscrizioneHackathon ..> VerificaRuolo
    LogicaIscrizioneHackathon ..> HackathonDao
    LogicaIscrizioneHackathon ..> IscrizioneDao
    LogicaIscrizioneHackathon ..> TeamDao
    LogicaSottomissione ..> VerificaRuolo
    LogicaSottomissione ..> HackathonDao
    LogicaSottomissione ..> IscrizioneDao
    LogicaSottomissione ..> SottomissioneDao
    LogicaMioTeam ..> VerificaRuolo
    LogicaMioTeam ..> TeamDao

    TeamDao ..> TeamRecord : crea
    SottomissioneDao ..> SottomissioneRecord : crea
    LogicaMioTeam ..> TeamDettaglioRecord : crea
    TeamDettaglioRecord o-- UtenteInfoPubblicheRecord
```

---

## Corrispondenza tra analisi e progetto

| Analisi | Progetto |
|---|---|
| `Utente`, sottoclassi per ruolo | `UtenteRecord` con il campo `ClasseUtente classe` (nessuna ereditarietà nel codice) |
| `Team` | `TeamRecord`, `TeamDettaglioRecord`, `TeamDao` |
| `Invito` | `InvitoRecord`, `StatoInvito`, `InvitoDao` |
| `Hackathon` | `HackathonPubblicoRecord`, `HackathonDettaglioRecord`, `HackathonDao` |
| `Iscrizione` | `IscrizioneDao` (tabella di associazione, senza record) |
| `Sottomissione` | `SottomissioneRecord`, `SottomissioneDao` |
| Classi di controllo | `Logica*` annotate `@Service` |
| Classi di confine | `*Boundary` annotate `@Component` (diventeranno controller REST con JWT) |
