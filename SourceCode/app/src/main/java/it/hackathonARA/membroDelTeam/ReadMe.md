# Package `membroDelTeam`

Responsabilità del **Membro del Team**: un Utente Registrato che appartiene a un team (classe `20`). Eredita le responsabilità dell'Utente Registrato e del Visitatore.

## Responsabilità

| Caso d'uso | Boundary | Control |
|---|---|---|
| Consulta hackathon (tutti) | `visualizzaHackathon` | `LogicaConsultazioneHackathon` |
| Consulta hackathon iscritti | `visualizzaHackathonIscritti` | `LogicaIscrizioneHackathon` |
| Iscrivi team | `iscriviTeam` | `LogicaIscrizioneHackathon.iscriviTeam` |
| Invia sottomissione | `inviaSottomissione` | `LogicaSottomissione` |
| Aggiorna sottomissione | `aggiornaSottomissione` | `LogicaSottomissione` |
| Visualizza sottomissione | `visualizzaSottomissione` | `LogicaSottomissione` |
| Visualizza team | `visualizzaMioTeam` | `LogicaMioTeam` |
| Invia richiesta di supporto | `inviaRichiestaSupporto` | `LogicaRichiestaSupporto` |
| Visualizza richieste di supporto del team | `visualizzaRichiesteSupporto` | `LogicaRichiestaSupporto` |
| Visualizza call di supporto | `visualizzaCallSupporto` | `LogicaRichiestaSupporto` |

## Struttura
- `mTBoundary/MembroDelTeamBoundary`: punto di ingresso. Ogni metodo riceve l'id dell'utente autenticato.
- `mTControl/`: logica di iscrizione, sottomissioni, consultazione del team e richieste di supporto.
- `mTEntity/`: vuoto; le richieste di supporto e le call stanno in `mentore/mEEntity`, perché il Mentore è chi le gestisce.
- Team e iscrizioni stanno nel package di componente `team`, le sottomissioni in `sottomissione`, gli hackathon in `hackathon`.

## Regole
**Iscrizione del team**, consentita solo se:
- l'hackathon è nello stato `IN_ISCRIZIONE`;
- la data di fine iscrizioni non è passata;
- il numero di membri non supera la dimensione massima dell'hackathon;
- il team non è già iscritto.

**Sottomissione**, consentita solo se:
- il team è iscritto all'hackathon;
- l'hackathon è nello stato `IN_CORSO`;
- la data di fine non è passata.

Ogni team ha al massimo una sottomissione per hackathon: prima si invia, poi si aggiorna fino alla scadenza.

Le scadenze si confrontano con un `Clock` iniettato da Spring, così i test possono fissare l'ora.

## Note
- I cambi di stato dell'hackathon spettano all'Organizzatore (`avanzaStato`). Le regole su iscrizione e consegna sono decise dalla fase corrente dell'hackathon (pattern State, package `hackathon`).
- Il voto è visibile nella sottomissione appena il Giudice lo assegna. Se deve restare nascosto fino a `CONCLUSO`, va aggiunto un controllo in `LogicaSottomissione`.

**Richiesta di supporto**, consentita solo se:
- il team è iscritto all'hackathon;
- l'hackathon è **in corso** (lo decide la fase, pattern State);
- la descrizione non è vuota e non supera i 2000 caratteri.

I Mentori dell'hackathon ricevono una notifica. Quando un Mentore propone una call, i membri del team ricevono una notifica con data e link e la ritrovano con *Visualizza call di supporto*.
