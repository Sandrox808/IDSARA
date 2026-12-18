# HackHub, iterazione 3: diagramma delle classi di analisi

**Perimetro dell'iterazione 3:** valutazione, proclamazione del vincitore e comunicazione degli aggiornamenti.

- **Membro dello Staff**: consulta gli hackathon assegnati e le loro sottomissioni;
- **Giudice**: valuta le sottomissioni con un giudizio scritto e un voto da 0 a 10;
- **Organizzatore**: proclama il vincitore; il premio viene pagato dal **Sistema di Pagamento**;
- **Utente Registrato**: legge le notifiche sui cambi di stato e sul vincitore.

Mentore, richieste di supporto, call e segnalazioni sono nell'iterazione 4.

---

## 1. Modello del dominio dell'iterazione

```mermaid
classDiagram
    direction TB

    class UtenteRegistrato {
        <<entity>>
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
        nome
    }
    class Hackathon {
        <<entity>>
        nome
        premio
        stato
    }
    class Iscrizione {
        <<entity>>
    }
    class Sottomissione {
        <<entity>>
        contenuto
        dataUltimaModifica
        voto
        giudizio
    }
    class Notifica {
        <<entity>>
        messaggio
        letta
        dataCreazione
    }
    class SistemaPagamento {
        <<sistema esterno>>
    }

    UtenteRegistrato <|-- MembroDelTeam
    UtenteRegistrato <|-- MembroDelloStaff
    MembroDelloStaff <|-- Organizzatore
    MembroDelloStaff <|-- Giudice
    MembroDelloStaff <|-- Mentore

    Organizzatore "1" --> "0..*" Hackathon : gestisce
    Giudice "1" --> "1" Hackathon : giudica
    Mentore "1..*" --> "1" Hackathon : affianca
    Team "1" --> "0..*" Iscrizione : effettua
    Iscrizione "0..*" --> "1" Hackathon : a
    Iscrizione "1" -- "0..1" Sottomissione : produce
    Giudice "1" --> "0..*" Sottomissione : valuta
    Hackathon "0..*" --> "0..1" Team : vincitore
    Hackathon "1" --> "0..*" Notifica : genera
    Notifica "0..*" --> "1" UtenteRegistrato : destinata a
    Organizzatore ..> SistemaPagamento : eroga il premio con
```

### Regole del dominio dell'iterazione 3

- Lo staff consulta l'elenco di **tutti** gli hackathon, ma le sottomissioni **solo** degli hackathon a cui è assegnato.
- Il Giudice valuta solo le sottomissioni del proprio hackathon, solo quando è in valutazione.
  Ogni valutazione ha un **breve giudizio scritto e un voto da 0 a 10**; fino alla proclamazione si può correggere.
- L'Organizzatore proclama **un solo** vincitore, quando l'hackathon è in valutazione e **tutte** le sottomissioni
  sono state giudicate. Il vincitore deve aver consegnato. Dopo la proclamazione l'hackathon è concluso.
- Il premio in denaro viene erogato al team vincitore dal Sistema di Pagamento.
- Ogni cambio di stato e la proclamazione producono una notifica per i membri dei team iscritti;
  il team vincitore riceve anche le congratulazioni e la conferma del pagamento.

---

## 2. Classi di analisi BCE dell'iterazione 3

```mermaid
classDiagram
    direction LR

    class MembroDelloStaffBoundary {
        <<boundary>>
        elencaHackathon()
        visualizzaHackathonAssegnati()
        visualizzaSottomissioni()
    }
    class GiudiceBoundary {
        <<boundary>>
        visualizzaSottomissioni()
        valutaSottomissione()
    }
    class OrganizzatoreBoundary {
        <<boundary>>
        avanzaStato()
        proclamaVincitore()
    }
    class UtenteRegistratoBoundary {
        <<boundary>>
        visualizzaNotifiche()
    }
    class SistemaPagamento {
        <<boundary - sistema esterno>>
        erogaPremio()
    }

    class LogicaConsultazioneStaff {
        <<control>>
        visualizzaHackathonAssegnati()
        visualizzaSottomissioni()
    }
    class LogicaValutazione {
        <<control>>
        valutaSottomissione()
    }
    class LogicaProclamazione {
        <<control>>
        proclamaVincitore()
    }
    class LogicaAvanzamentoHackathon {
        <<control>>
        avanzaStato()
    }
    class ComunicazioneAggiornamenti {
        <<control>>
        comunicaCambioStato()
        comunicaVincitore()
    }
    class LogicaNotifiche {
        <<control>>
        visualizzaNotifiche()
    }
    class CicloDiVitaHackathon {
        <<control>>
        consentiValutazione()
        concludi()
    }

    class Hackathon {
        <<entity>>
    }
    class Sottomissione {
        <<entity>>
    }
    class Team {
        <<entity>>
    }
    class Notifica {
        <<entity>>
    }

    MembroDelloStaffBoundary --> LogicaConsultazioneStaff
    GiudiceBoundary --> LogicaConsultazioneStaff
    GiudiceBoundary --> LogicaValutazione
    OrganizzatoreBoundary --> LogicaAvanzamentoHackathon
    OrganizzatoreBoundary --> LogicaProclamazione
    UtenteRegistratoBoundary --> LogicaNotifiche

    LogicaConsultazioneStaff --> Hackathon
    LogicaConsultazioneStaff --> Sottomissione
    LogicaValutazione --> CicloDiVitaHackathon
    LogicaValutazione --> Sottomissione
    LogicaProclamazione --> CicloDiVitaHackathon
    LogicaProclamazione --> Sottomissione
    LogicaProclamazione --> Team
    LogicaProclamazione --> Hackathon
    LogicaProclamazione --> ComunicazioneAggiornamenti
    LogicaAvanzamentoHackathon --> ComunicazioneAggiornamenti
    ComunicazioneAggiornamenti --> Notifica
    ComunicazioneAggiornamenti --> SistemaPagamento
    LogicaNotifiche --> Notifica
```

`ComunicazioneAggiornamenti` è la responsabilità "avvisare chi è interessato quando l'hackathon cambia":
in progetto diventa il pattern **Observer** (`NotificatoreHackathon` e i suoi osservatori).
`CicloDiVitaHackathon` è lo stesso dell'iterazione 2 (pattern State).
