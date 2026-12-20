# Package `condiviso`

Logica di **verifica e controllo** usata da più attori: validazione dell'input, controllo dei ruoli ed eccezioni di dominio.

Il package non contiene dati: le entity stanno nel package dell'attore che le possiede (`utenteRegistrato`, `mentore`) o nel package del componente a cui appartengono (`hackathon`, `team`, `sottomissione`).

## Contenuto

| Elemento | Stereotipo | Descrizione |
|---|---|---|
| `ClasseUtente` | supporto | Codici della colonna `utente.class` (0, 10, 20, 31, 32, 33), usati nei controlli di ruolo |
| `VerificaRuolo` | Control | Controlli comuni sul ruolo di chi esegue un'operazione: utente, membro di un team, staff, Organizzatore, Giudice o Mentore di un hackathon |
| `ValidazioneInput` | supporto | Controlli di formato usati dalle Boundary: testi e lunghezze massime, mail, password, id, voto 0–10, date |
| `eccezioni/` | supporto | Eccezioni di dominio, una per ogni tipo di errore |

## Eccezioni

| Eccezione | Quando | Codice HTTP previsto |
|---|---|---|
| `DatiNonValidiException` | Campo vuoto, troppo lungo, mail non valida | 400 |
| `CredenzialiNonValideException` | Accesso con mail o password errate | 401 |
| `RisorsaNonTrovataException` | Utente, team, hackathon, invito, richiesta o segnalazione non esistenti | 404 |
| `OperazioneNonConsentitaException` | Ruolo sbagliato, scadenza passata, duplicati | 403 / 409 |

## Convenzioni del progetto

### Architettura BCE
I package sono di due tipi:
- **package di attore** (`utenteVisitatore`, `utenteRegistrato`, `membroDelTeam`, `membroDelloStaff`, `organizzatore`, `giudice`, `mentore`): contengono i casi d'uso di quell'attore;
- **package di componente** (`hackathon`, `team`, `sottomissione`): contengono i dati e la logica di un oggetto del dominio usato da più attori.

Ogni package è diviso in sottopackage:
- **Boundary**: punto di ingresso; controlla il formato dell'input e delega ai Control. Diventerà il controller REST chiamato dalla CLI.
- **Control**: logica di business e regole della traccia.
- **Entity**: record dei dati e DAO che eseguono l'SQL con `JdbcClient`.

### Tag Javadoc
Ogni classe e ogni metodo ha un Javadoc con tag personalizzati, registrati in `app/build.gradle.kts`:
- `@bce Boundary|Control|Entity`: stereotipo della classe.
- `@principale ...`: metodo tracciato in Visual Paradigm. Il testo indica il caso d'uso (`UC ...`) che il metodo realizza. Sono principali i metodi pubblici di Boundary, Control e DAO.
- `@supporto ...`: metodo interno di controllo o di supporto (metodi privati, costruttori, conversioni). Non va nei diagrammi.

Per generare la documentazione: `gradlew javadoc`. Il risultato si trova in `app/build/docs/javadoc`.

### Identificativi
Gli id non si calcolano nel codice. Le colonne `id` sono `IDENTITY`: il database genera il valore e il DAO lo legge con `INSERT ... RETURNING id`.

### Schema del database
L'applicazione non crea tabelle. Le modifiche allo schema stanno in `db/` e si eseguono a mano.
