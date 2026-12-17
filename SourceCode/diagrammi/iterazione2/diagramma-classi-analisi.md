# HackHub, iterazione 2: diagramma delle classi di analisi

**Perimetro dell'iterazione 2:** l'**Organizzatore** e il ciclo di vita dell'hackathon.

- *Crea hackathon* con tutte le informazioni essenziali della traccia, compresi **un Giudice e uno o più Mentori**;
- *Aggiungi mentore* dopo la creazione;
- *Avanza stato*: l'Organizzatore fa avanzare l'hackathon nel suo ciclo di vita.

Giudice, Mentore, proclamazione del vincitore e notifiche sono nelle iterazioni 3 e 4.

Come nell'iterazione 1, l'analisi descrive il problema e non il codice:
attributi senza tipo, responsabilità senza parametri, nessuna classe tecnica.
I pattern (Builder, State) compaiono solo nel diagramma di progetto.

---

## 1. Modello del dominio dell'iterazione

```mermaid
classDiagram
    direction TB

    class UtenteRegistrato {
        <<entity>>
        nome
        nomePubblico
        mail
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
    }

    class Hackathon {
        <<entity>>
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
    class StatoHackathon {
        <<enumeration>>
        IN_ISCRIZIONE
        IN_CORSO
        IN_VALUTAZIONE
        CONCLUSO
    }

    UtenteRegistrato <|-- MembroDelloStaff
    MembroDelloStaff <|-- Organizzatore
    MembroDelloStaff <|-- Giudice
    MembroDelloStaff <|-- Mentore

    Organizzatore "1" --> "0..*" Hackathon : crea e gestisce
    Hackathon "1" --> "1" Giudice : è giudicato da
    Hackathon "1" --> "1..*" Mentore : è affiancato da
    Hackathon --> StatoHackathon : si trova in
    Team "0..*" --> "0..*" Hackathon : si iscrive a
```

### Regole del dominio dell'iterazione 2

- L'Organizzatore non si registra: il suo account è inserito a mano. Gestisce solo gli hackathon che ha creato.
- Alla creazione servono tutte le informazioni essenziali: nome, regolamento, scadenza iscrizioni,
  date di inizio e fine, luogo, **premio in denaro**, dimensione massima del team, **un Giudice e almeno un Mentore**.
- Date coerenti: fine iscrizioni ≤ inizio < fine; le iscrizioni devono chiudersi nel futuro.
- Giudice e Mentori sono utenti registrati **liberi** (senza team e senza altri incarichi).
  Ogni account ha un solo scopo ed è assegnato a **un solo hackathon**.
- I Mentori si possono aggiungere anche dopo la creazione, ma non a un hackathon concluso.
- Lo stato avanza solo in avanti:
  - in iscrizione → in corso, dopo la scadenza delle iscrizioni;
  - in corso → in valutazione, dopo la data di fine (scadenza delle sottomissioni);
  - in valutazione → concluso, solo proclamando il vincitore (iterazione 3).

---

## 2. Classi di analisi BCE dell'iterazione 2

```mermaid
classDiagram
    direction LR

    class OrganizzatoreBoundary {
        <<boundary>>
        creaHackathon()
        aggiungiMentore()
        avanzaStato()
    }

    class LogicaCreazioneHackathon {
        <<control>>
        creaHackathon()
    }
    class LogicaStaffHackathon {
        <<control>>
        aggiungiMentore()
    }
    class LogicaAvanzamentoHackathon {
        <<control>>
        avanzaStato()
    }
    class CicloDiVitaHackathon {
        <<control>>
        consentiIscrizione()
        consentiConsegna()
        consentiValutazione()
        consentiAggiuntaMentore()
        statoSuccessivo()
    }
    class LogicaIscrizioneHackathon {
        <<control>>
        iscriviTeam()
    }
    class LogicaSottomissione {
        <<control>>
        inviaSottomissione()
        aggiornaSottomissione()
    }

    class Hackathon {
        <<entity>>
    }
    class Utente {
        <<entity>>
    }
    class AssegnazioneMentore {
        <<entity>>
    }

    OrganizzatoreBoundary --> LogicaCreazioneHackathon
    OrganizzatoreBoundary --> LogicaStaffHackathon
    OrganizzatoreBoundary --> LogicaAvanzamentoHackathon

    LogicaCreazioneHackathon --> Hackathon
    LogicaCreazioneHackathon --> Utente
    LogicaCreazioneHackathon --> AssegnazioneMentore
    LogicaStaffHackathon --> Hackathon
    LogicaStaffHackathon --> Utente
    LogicaStaffHackathon --> AssegnazioneMentore
    LogicaStaffHackathon --> CicloDiVitaHackathon
    LogicaAvanzamentoHackathon --> Hackathon
    LogicaAvanzamentoHackathon --> CicloDiVitaHackathon

    LogicaIscrizioneHackathon --> CicloDiVitaHackathon
    LogicaSottomissione --> CicloDiVitaHackathon
```

`CicloDiVitaHackathon` è la responsabilità "che cosa si può fare in ogni stato": in analisi è
una sola classe di controllo, in progetto diventa il pattern State (`FaseHackathon` e le sue
quattro sottoclassi). Le classi del Membro del Team sono quelle dell'iterazione 1, che ora
consultano il ciclo di vita invece di controllare lo stato da sole.
