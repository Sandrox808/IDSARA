# HackHub

Piattaforma per la gestione di hackathon, sviluppata come progetto universitario.

Un **Organizzatore** crea l'hackathon e ne sceglie lo staff (un Giudice e uno o più Mentori). I **team** si iscrivono, consegnano una sottomissione e chiedono supporto ai Mentori. Il **Giudice** valuta le sottomissioni. L'Organizzatore proclama il vincitore, e un **Sistema di Pagamento** esterno eroga il premio.

| | |
|---|---|
| Linguaggio | Java 25 |
| Framework | Spring Boot 4 (solo `spring-boot-starter-jdbc`: niente web per ora) |
| Build | Gradle (wrapper incluso) |
| Database | PostgreSQL, SQL scritto a mano con `JdbcClient` (niente JPA, per scelta) |
| Test | JUnit 5, Mockito, AssertJ |
| Frontend previsto | CLI in Go che chiama API REST con JWT |

---

## Avvio

1. **Database.** Creare il database `HackathonDB` con lo schema di base, poi eseguire a mano, in ordine, gli script di `db/`:
   `iterazione1.sql`, `iterazione2.sql`, `iterazione2b.sql`.
   L'applicazione **non crea tabelle** (`spring.sql.init.mode=never`).
   `iterazione2.sql` inserisce anche l'Organizzatore di prova: `organizzatore@hackhub.it` / `organizzatore`.
2. **Connessione.** È configurata in `app/src/main/resources/application.properties`: `localhost:5432`, utente `postgres`. La password si legge dalla variabile `DB_PASSWORD`; se manca, vale `password`.
3. **Comandi.**

   | Comando | Effetto |
   |---|---|
   | `gradlew :app:test` | esegue i test (107, senza database: i DAO sono simulati con Mockito) |
   | `gradlew :app:javadoc` | genera la documentazione in `app/build/docs/javadoc` |
   | `gradlew :app:bootRun` | avvia l'applicazione |

---

## Architettura

### BCE
Il codice segue lo schema **Boundary / Control / Entity**:
- **Boundary**: punto di ingresso; controlla il formato dell'input e delega. Nell'iterazione 5 diventerà il controller REST.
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

### Convenzioni
- **Javadoc** su ogni classe e metodo, con tag personalizzati:
  - `@bce` indica lo stereotipo;
  - `@principale` indica un metodo tracciato in Visual Paradigm, con il caso d'uso;
  - `@supporto` indica un metodo interno.
- **Eccezioni di dominio**, che con le API REST diventeranno codici HTTP:

  | Eccezione | Codice HTTP |
  |---|---|
  | `DatiNonValidiException` | 400 |
  | `CredenzialiNonValideException` | 401 |
  | `OperazioneNonConsentitaException` | 403 |
  | `RisorsaNonTrovataException` | 404 |
- **Concorrenza**: un'operazione eseguita due volte nello stesso momento ha effetto una volta sola.
  - Le chiavi uniche del database bloccano i duplicati.
  - Gli aggiornamenti condizionati (`UPDATE ... WHERE stato = 'APERTA'`) applicano un cambio di stato una sola volta.
  - Le operazioni con più scritture sono `@Transactional`.
- **Orario**: il codice legge l'ora da un bean `Clock`, così i test usano una data fissa.
- **Password in chiaro**: scelta voluta, la crittografia non rientra negli obiettivi del progetto.

---

## Iterazioni

Ogni iterazione ha i diagrammi delle classi di analisi e di progetto, in Mermaid, in `diagrammi/iterazioneN/`. Le iterazioni chiuse sono salvate come `iterazioneN.zip`.

### Iterazione 1: Visitatore, Utente Registrato, Membro del Team

| Attore | Casi d'uso |
|---|---|
| Visitatore | Registrazione, Accesso, Consulta hackathon |
| Utente Registrato | Crea team, Invita utente, Visualizza / Accetta / Rifiuta inviti, Consulta dettaglio hackathon |
| Membro del Team | Consulta tutti gli hackathon e quelli a cui è iscritto, Iscrivi team, Invia / Aggiorna / Visualizza sottomissione, Visualizza il proprio team |

Regole principali:
- un utente sta in un solo team;
- il nome del team è unico, senza distinzione tra maiuscole e minuscole;
- l'iscrizione è aperta solo fino alla scadenza e rispetta la dimensione massima del team;
- la sottomissione si aggiorna fino alla data di fine.

Database (`db/iterazione1.sql`): tabella `invito`, contenuto e data della sottomissione, sequenze degli id allineate (utenti da `100000`).

### Iterazione 2: Organizzatore, pattern Builder e State

| Attore | Casi d'uso |
|---|---|
| Organizzatore | **Crea hackathon**: nome, regolamento, date, luogo, premio in euro, dimensione massima del team, un Giudice e almeno un Mentore. **Aggiungi mentore**. **Avanza stato** |

- **Builder** per la creazione. Il premio è un importo numerico con al massimo due decimali. Il Giudice non può essere anche Mentore, e l'Organizzatore non può avere né l'uno né l'altro ruolo.
- **State** per il ciclo di vita. I controlli di iscrizione e consegna dell'iterazione 1 sono passati alle fasi.
- **Riorganizzazione dei package**: i dati dell'hackathon, del team e delle sottomissioni sono passati nei package di componente, e `condiviso` contiene solo controlli.

Database:
- `db/iterazione2.sql`:
  - colonna `hackathon.organizzatore` e colonna `sottomissione.giudizio`;
  - tabelle `richiesta_supporto`, `call_supporto`, `segnalazione` e `notifica`;
  - l'Organizzatore di prova.
- `db/iterazione2b.sql`:
  - `premio` diventa `NUMERIC(10,2)` maggiore di zero;
  - Giudice obbligatorio;
  - un Giudice o un Mentore è assegnato a un solo hackathon.

### Iterazione 3: Giudice, staff, proclamazione, pattern Observer

| Attore | Casi d'uso |
|---|---|
| Membro dello Staff | Consulta tutti gli hackathon, Visualizza hackathon assegnati, Visualizza sottomissioni (solo dei propri hackathon) |
| Giudice | **Valuta sottomissione** con un breve giudizio scritto e un voto 0–10, solo in valutazione e correggibile fino alla proclamazione |
| Organizzatore | **Proclama vincitore**: un solo vincitore, solo quando tutte le sottomissioni sono valutate |
| Utente Registrato | **Visualizza notifiche** |
| Sistema di Pagamento | eroga il premio al team vincitore (`SistemaPagamento`, implementato da `PagamentoSimulato`) |

**Observer**: `NotificatoreHackathon` riceve gli eventi `CAMBIO_STATO` e `VINCITORE_PROCLAMATO` e li inoltra a tre osservatori.

| Osservatore | Effetto |
|---|---|
| `NotificaPartecipanti` | scrive ai membri di tutti i team iscritti |
| `NotificaVincitore` | manda le congratulazioni al team vincitore |
| `ErogazionePremio` | paga il premio e comunica il numero di transazione |

Le notifiche si salvano nella tabella `notifica`, perché la CLI non riceve messaggi in tempo reale. Se un osservatore fallisce, la proclamazione viene annullata.

### Iterazione 4: Mentore, supporto e segnalazioni

| Attore | Casi d'uso |
|---|---|
| Membro del Team | **Invia richiesta di supporto** (solo a hackathon in corso), Visualizza le proprie richieste e le call proposte |
| Mentore | Visualizza sottomissioni, **Visualizza richieste di supporto**, **Proponi call** tramite il Calendar esterno, **Segnala team** |
| Organizzatore | **Visualizza segnalazioni**, **Gestisci segnalazione** |
| Calendar | prenota la call e restituisce il link (`SistemaCalendar`, implementato da `CalendarSimulato`) |

Regole principali:
- la call è fissata nel futuro ed entro la fine dell'hackathon;
- ogni richiesta riceve una sola call, anche se due Mentori rispondono insieme;
- non si segnala un team di un hackathon concluso;
- ogni segnalazione si gestisce una volta sola.

Ogni passaggio avvisa chi è interessato:

| Evento | Chi viene avvisato |
|---|---|
| Nuova richiesta di supporto | i Mentori dell'hackathon |
| Call proposta | i membri del team |
| Nuova segnalazione | l'Organizzatore |
| Segnalazione gestita | il Mentore che l'ha inviata |

Il pattern State ha due nuove operazioni: `verificaSupporto` e `verificaSegnalazione`. Il database non è cambiato.

### Riepilogo

| Iterazione | Attori | Pattern | Script DB | Test |
|---|---|---|---|---|
| 1 | Visitatore, Utente Registrato, Membro del Team | – | `iterazione1.sql` | 28 |
| 2 | Organizzatore | Builder, State | `iterazione2.sql`, `iterazione2b.sql` | 64 |
| 3 | Staff, Giudice, Organizzatore, Pagamento | Observer | – | 84 |
| 4 | Mentore, Membro del Team, Organizzatore, Calendar | State esteso | – | 107 |

### Prossime iterazioni

| Iterazione | Contenuto |
|---|---|
| 5 | API REST sopra le Boundary, login con JWT, traduzione delle eccezioni in codici HTTP, test sul database reale |
| 6 | CLI in Go |
| 7 | Pulizia: package vuoti e di componente inutilizzati, diagrammi finali allineati a Visual Paradigm |

---

## Struttura del repository

```
Hackathon A.R.A/
├── app/
│   ├── src/main/java/it/hackathonARA/   codice, un ReadMe.md per package
│   ├── src/main/resources/              application.properties
│   └── src/test/java/it/hackathonARA/   test dei Control e dei pattern
├── db/                                  script SQL da eseguire a mano
├── diagrammi/iterazioneN/               diagrammi delle classi (analisi e progetto)
└── gradlew, settings.gradle.kts         build Gradle
```
