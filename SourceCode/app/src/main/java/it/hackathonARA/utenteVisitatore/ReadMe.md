# Package `utenteVisitatore`

Responsabilità del **Visitatore**: chi usa la piattaforma senza essere autenticato.

## Responsabilità

| Caso d'uso | Boundary | Control |
|---|---|---|
| Registrazione | `registrati` | `LogicaRegistrazione.registra` |
| Accesso | `accedi` | `LogicaAccesso.accedi` |
| Consulta hackathon | `elencaHackathon`, `visualizzaHackathon` | `LogicaConsultazioneHackathon` |

Registrazione e accesso stanno qui, e non in `utenteRegistrato`, perché li esegue chi non è ancora autenticato. Il risultato è un Utente Registrato.

## Struttura
- `uVBoundary/UtenteVisitatoreBoundary`: controlla il formato dell'input (mail, lunghezze, password di almeno 8 caratteri) e delega ai Control.
- `uVControl/`: logica di registrazione, accesso e consultazione pubblica.
- Non c'è un package Entity: il Visitatore non ha dati propri. Usa `UtenteDao` (package `utenteRegistrato`) e `HackathonDao` (package `hackathon`).

## Regole
- La mail viene salvata in minuscolo e deve essere unica (vincolo `utente_mail_key`).
- Il nuovo utente riceve la classe `10` (`ClasseUtente.REGISTRATO`) e un id generato dal database.
- Se l'accesso fallisce, il messaggio è sempre "Mail o password non corrette", così non si rivela quali mail sono registrate.
- Informazioni pubbliche di un hackathon: nome, stato, date, luogo, premio e dimensione massima del team. Regolamento, staff e vincitore sono riservati agli utenti registrati.
- Logout: con JWT non serve logica lato server, perché il client cancella il token.

## Da fare
- Salvare la password come hash (BCrypt) invece che in chiaro. Cambiano solo `LogicaAccesso.passwordCorrisponde` e la registrazione.
