# HackHub, iterazione 1: diagramma delle classi di analisi

Il diagramma di analisi descrive **il dominio del problema**, non il codice.
Per questo:

- gli attributi non hanno tipo né visibilità;
- non compaiono classi tecniche (DAO, record, eccezioni, Spring);
- le associazioni hanno nome e molteplicità;
- le classi di confine e di controllo sono una per caso d'uso o per attore, con le sole responsabilità.

Il diagramma copre tutto il dominio della traccia, anche le parti dello staff
non ancora implementate (iterazione 2).

---

## 1. Modello del dominio (classi entity)

```mermaid
classDiagram
    direction TB

    class Utente {
        <<entity>>
        id
        classe
    }
    class UtenteVisitatore {
        <<entity>>
    }
    class UtenteRegistrato {
        <<entity>>
        nome
        nomePubblico
        mail
        password
    }
    class MembroDelTeam {
        <<entity>>
    }
    class MembroDelloStaff {
        <<entity>>
    }
    class Organizzatore {
        <<entity>>
    }
    class Giudice {
        <<entity>>
    }
    class Mentore {
        <<entity>>
    }

    class Team {
        <<entity>>
        id
        nome
    }
    class Invito {
        <<entity>>
        id
        stato
        dataCreazione
    }
    class Hackathon {
        <<entity>>
        id
        nome
        regolamento
        dataFineIscrizione
        dataInizio
        dataFine
        luogo
        premio
        dimensioneTeamMassima
        stato
    }
    class Iscrizione {
        <<entity>>
    }
    class Sottomissione {
        <<entity>>
        contenuto
        dataUltimaModifica
    }
    class Valutazione {
        <<entity>>
        voto
        giudizio
    }
    class RichiestaSupporto {
        <<entity>>
        descrizione
        stato
    }
    class Call {
        <<entity>>
        dataOra
        link
    }
    class Segnalazione {
        <<entity>>
        descrizione
        data
    }
    class StatoHackathon {
        <<enumeration>>
        IN_ISCRIZIONE
        IN_CORSO
        IN_VALUTAZIONE
        CONCLUSO
    }

    class Calendar {
        <<sistema esterno>>
    }
    class SistemaPagamento {
        <<sistema esterno>>
    }

    %% Gerarchia degli utenti (classe 00, 10, 20, 31, 32, 33)
    Utente <|-- UtenteVisitatore
    Utente <|-- UtenteRegistrato
    UtenteRegistrato <|-- MembroDelTeam
    UtenteRegistrato <|-- MembroDelloStaff
    MembroDelloStaff <|-- Organizzatore
    MembroDelloStaff <|-- Giudice
    MembroDelloStaff <|-- Mentore

    %% Team e inviti
    Team "1" o-- "1..*" MembroDelTeam : composto da
    UtenteRegistrato "1" --> "0..*" Invito : invia
    UtenteRegistrato "1" --> "0..*" Invito : riceve
    Invito "0..*" --> "1" Team : per entrare in

    %% Hackathon e staff
    Organizzatore "1" --> "0..*" Hackathon : crea e gestisce
    Giudice "1" --> "0..*" Hackathon : valuta
    Mentore "1..*" --> "0..*" Hackathon : supporta
    Hackathon --> StatoHackathon : si trova in

    %% Iscrizioni e sottomissioni
    Team "1" --> "0..*" Iscrizione : effettua
    Iscrizione "0..*" --> "1" Hackathon : a
    Iscrizione "1" -- "0..1" Sottomissione : produce
    Sottomissione "1" -- "0..1" Valutazione : riceve
    Giudice "1" --> "0..*" Valutazione : assegna
    Hackathon "0..*" --> "0..1" Team : proclama vincitore

    %% Supporto dei mentori
    Team "1" --> "0..*" RichiestaSupporto : apre
    RichiestaSupporto "0..*" --> "1" Hackathon : riguarda
    Mentore "1" --> "0..*" RichiestaSupporto : gestisce
    Mentore "1" --> "0..*" Call : propone
    Call "0..*" --> "1" RichiestaSupporto : risponde a
    Mentore "1" --> "0..*" Segnalazione : invia
    Segnalazione "0..*" --> "1" Team : riguarda
    Organizzatore "1" --> "0..*" Segnalazione : esamina

    %% Sistemi esterni
    Call ..> Calendar : prenotata su
    Organizzatore ..> SistemaPagamento : eroga il premio con
```

### Regole del dominio che il diagramma non mostra

- Un utente appartiene **al massimo a un team** e lo staff non può far parte di un team.
- Un team può avere **al più un invito in attesa** per lo stesso destinatario.
- Un hackathon ha **un solo organizzatore, un solo giudice e almeno un mentore**.
- Un team si iscrive solo se l'hackathon è `IN_ISCRIZIONE`, prima di `dataFineIscrizione`
  e se il numero dei membri non supera `dimensioneTeamMassima`.
- La sottomissione si invia e si modifica solo con l'hackathon `IN_CORSO` e prima di `dataFine`.
- Il voto è un intero da 0 a 10 e si assegna solo con l'hackathon `IN_VALUTAZIONE`.
- Il vincitore si proclama solo tra i team iscritti, poi l'hackathon passa a `CONCLUSO`.

---

## 2. Classi di analisi BCE (iterazione 1)

Una classe di confine per attore, una classe di controllo per gruppo di casi d'uso.
Le operazioni sono responsabilità, senza parametri né tipi.

```mermaid
classDiagram
    direction LR

    class UtenteVisitatoreBoundary {
        <<boundary>>
        registrati()
        accedi()
        elencaHackathon()
        visualizzaHackathon()
    }
    class UtenteRegistratoBoundary {
        <<boundary>>
        creaTeam()
        invitaUtente()
        visualizzaInvitiRicevuti()
        accettaInvito()
        rifiutaInvito()
        visualizzaDettaglioHackathon()
    }
    class MembroDelTeamBoundary {
        <<boundary>>
        visualizzaHackathon()
        visualizzaHackathonIscritti()
        iscriviTeam()
        inviaSottomissione()
        aggiornaSottomissione()
        visualizzaSottomissione()
        visualizzaMioTeam()
    }

    class LogicaRegistrazione {
        <<control>>
        registra()
    }
    class LogicaAccesso {
        <<control>>
        accedi()
    }
    class LogicaConsultazioneHackathon {
        <<control>>
        elencaHackathon()
        visualizzaHackathon()
    }
    class LogicaTeam {
        <<control>>
        creaTeam()
    }
    class LogicaInviti {
        <<control>>
        invitaUtente()
        visualizzaInvitiRicevuti()
        accettaInvito()
        rifiutaInvito()
    }
    class LogicaHackathonUtente {
        <<control>>
        visualizzaDettaglioHackathon()
    }
    class LogicaIscrizioneHackathon {
        <<control>>
        iscriviTeam()
        visualizzaHackathonIscritti()
    }
    class LogicaSottomissione {
        <<control>>
        inviaSottomissione()
        aggiornaSottomissione()
        visualizzaSottomissione()
    }
    class LogicaMioTeam {
        <<control>>
        visualizzaMioTeam()
    }

    class Utente {
        <<entity>>
    }
    class Team {
        <<entity>>
    }
    class Invito {
        <<entity>>
    }
    class Hackathon {
        <<entity>>
    }
    class Iscrizione {
        <<entity>>
    }
    class Sottomissione {
        <<entity>>
    }

    UtenteVisitatoreBoundary --> LogicaRegistrazione
    UtenteVisitatoreBoundary --> LogicaAccesso
    UtenteVisitatoreBoundary --> LogicaConsultazioneHackathon

    UtenteRegistratoBoundary --> LogicaTeam
    UtenteRegistratoBoundary --> LogicaInviti
    UtenteRegistratoBoundary --> LogicaHackathonUtente

    MembroDelTeamBoundary --> LogicaConsultazioneHackathon
    MembroDelTeamBoundary --> LogicaIscrizioneHackathon
    MembroDelTeamBoundary --> LogicaSottomissione
    MembroDelTeamBoundary --> LogicaMioTeam

    LogicaRegistrazione --> Utente
    LogicaAccesso --> Utente
    LogicaConsultazioneHackathon --> Hackathon
    LogicaTeam --> Utente
    LogicaTeam --> Team
    LogicaTeam --> Invito
    LogicaInviti --> Utente
    LogicaInviti --> Team
    LogicaInviti --> Invito
    LogicaInviti --> Iscrizione
    LogicaHackathonUtente --> Hackathon
    LogicaIscrizioneHackathon --> Hackathon
    LogicaIscrizioneHackathon --> Iscrizione
    LogicaIscrizioneHackathon --> Team
    LogicaSottomissione --> Hackathon
    LogicaSottomissione --> Iscrizione
    LogicaSottomissione --> Sottomissione
    LogicaMioTeam --> Team
```
