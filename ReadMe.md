> Questo progetto è il progetto di laboratorio di **Ingegneria del Software 25/26** – Traccia **Hackathon**.

**Team:** Gruppo ARA

**Componenti:**
- Leonardo Alessandroni
- Sebastiano Rita

---

# HackHub

Piattaforma per la gestione di hackathon, sviluppata come progetto universitario.

Un **Organizzatore** crea l'hackathon e ne sceglie lo staff (un Giudice e uno o più Mentori). I **team** si iscrivono, consegnano una sottomissione e chiedono supporto ai Mentori. Il **Giudice** valuta le sottomissioni. L'Organizzatore proclama il vincitore, e un **Sistema di Pagamento** esterno eroga il premio.

|            |                                                                                                   |
| ---------- | ------------------------------------------------------------------------------------------------- |
| Linguaggio | Java 25                                                                                           |
| Framework  | Spring Boot 4: `spring-boot-starter-jdbc` e `spring-boot-starter-webmvc` (API REST)               |
| Build      | Gradle (wrapper incluso)                                                                          |
| Database   | PostgreSQL, SQL scritto a mano con `JdbcClient` (niente JPA, per scelta)                          |


---

## Avvio

1. **Database.** Creare il database `HackathonDB` con lo schema di base, poi eseguire a mano, in ordine, gli script di `db/`:
   `iterazione1.sql`, `iterazione2.sql`, `iterazione2b.sql`.
   L'applicazione **non crea tabelle** (`spring.sql.init.mode=never`).
   `iterazione2.sql` inserisce anche l'Organizzatore di prova: `organizzatore@hackhub.it` / `organizzatore`.
2. **Connessione.** È configurata in `app/src/main/resources/application.properties`: `localhost:5432`, utente `postgres`. La password si legge dalla variabile `DB_PASSWORD`; se manca, vale `password`.
3. **Segreto JWT.** Si legge da `JWT_SEGRETO` (almeno 32 caratteri); se manca, vale un segreto di sviluppo adatto solo al locale.
4. **Comandi.**

   | Comando | Effetto |
   |---|---|
   | `gradlew :app:test` | esegue i test (126, senza database: DAO e Boundary sono simulati con Mockito) |
   | `gradlew :app:javadoc` | genera la documentazione in `app/build/docs/javadoc` |
   | `gradlew :app:bootRun` | avvia il server REST su `http://localhost:8080` |

5. **CLI.** Con il server avviato, dalla cartella della CLI: `go run .` (oppure `go build -o hackhub.exe .` e poi `hackhub.exe`). Il server si cambia con `-server` o con `HACKHUB_SERVER`.

---

## Architettura

### BCE
Il codice segue lo schema **Boundary / Control / Entity**:
- **Boundary**: punto di ingresso; controlla il formato dell'input e delega. Ogni attore ha anche un controller REST, nello stesso package, che traduce le richieste HTTP in chiamate alla Boundary.
- **Control**: regole della traccia e logica di business.
- **Entity**: record dei dati e DAO con l'SQL.

La dipendenza va sempre da Boundary a Control a Entity. I servizi esterni (Pagamento, Calendar) sono Boundary verso un attore esterno.

### Package
Sotto `app/src/main/java/it/hackathonARA`. Ogni package ha il suo `ReadMe.md` con casi d'uso, struttura e regole.

| Package | Tipo | Prefisso | Contenuto |
|---|---|---|---|
| `utenteVisitatore` | attore | `uV` | registrazione, accesso, consultazione pubblica |
| `utenteRegistrato` | attore | `uR` | team, inviti, dettaglio hackathon, notifiche |
| `membroDelTeam` | attore | `mT` | iscrizione, sottomissione, richieste di supporto |
| `membroDelloStaff` | attore | `mS` | consultazioni comuni a tutto lo staff |
| `organizzatore` | attore | `oR` | creazione, staff, ciclo di vita, proclamazione, segnalazioni, Sistema di Pagamento |
| `giudice` | attore | `gI` | valutazione delle sottomissioni |
| `mentore` | attore | `mE` | richieste di supporto, call con il Calendar, segnalazioni |
| `hackathon` | componente | `h` | dati dell'hackathon, pattern State e Observer |
| `team` | componente | `t` | team e iscrizioni |
| `sottomissione` | componente | `s` | sottomissioni e valutazioni |
| `condiviso` | trasversale | – | controlli di ruolo, validazione dell'input, eccezioni |
| `rest` | trasversale | – | token JWT, autenticazione delle richieste, eccezioni → codici HTTP |

### Ruoli
Il ruolo è la colonna `utente.class`: `10` Registrato, `20` Membro del Team, `31` Mentore, `32` Giudice, `33` Organizzatore. Ogni account ha **un solo scopo**: un Giudice o un Mentore non fa parte di un team ed è assegnato a un solo hackathon. Gli Organizzatori si inseriscono a mano nel database.

### Pattern di progettazione

| Pattern | Tipo | Dove | A cosa serve |
|---|---|---|---|
| **Builder** | creazionale | `hackathon.hEntity.NuovoHackathon.Builder`; director `organizzatore.oRControl.LogicaCreazioneHackathon` | costruire l'hackathon passo per passo e raccogliere tutti gli errori di validazione in un solo messaggio |
| **State** | comportamentale | `hackathon.hControl.FaseHackathon` e quattro fasi; contesto `LogicaAvanzamentoHackathon` | decidere cosa è consentito in ogni stato (iscrizione, consegna, supporto, valutazione, ...) e verso quale stato si avanza |
| **Observer** | comportamentale | `hackathon.hControl.NotificatoreHackathon` e tre osservatori | avvisare partecipanti e vincitore e pagare il premio, senza che chi cambia l'hackathon conosca i destinatari |

### Ciclo di vita dell'hackathon

```
IN_ISCRIZIONE ──avanza──▶ IN_CORSO ──avanza──▶ IN_VALUTAZIONE ──proclama vincitore──▶ CONCLUSO
```

Avanza solo l'Organizzatore, e solo dopo la scadenza corrispondente.

| Fase | Iscrizione | Consegna | Supporto | Valutazione | Nuovi mentori e segnalazioni |
|---|---|---|---|---|---|
| in iscrizione | fino alla scadenza | – | – | – | ✔ |
| in corso | – | fino alla data di fine | ✔ | – | ✔ |
| in valutazione | – | – | – | ✔ | ✔ |
| conclusa | – | – | – | – | – |
