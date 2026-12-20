# Package `mentore`

Responsabilità del **Mentore** (classe `31`): supporta i team iscritti all'hackathon a cui è assegnato. Un account Mentore ha un solo scopo, non può far parte di un team ed è assegnato a un solo hackathon, scelto dall'Organizzatore alla creazione o aggiunto in seguito.

## Responsabilità

| Caso d'uso | Boundary | Control |
|---|---|---|
| Visualizza sottomissioni | `visualizzaSottomissioni` | `membroDelloStaff.LogicaConsultazioneStaff` |
| Visualizza richieste di supporto | `visualizzaRichiesteSupporto` | `LogicaSupporto` |
| Proponi call | `proponiCall` | `LogicaSupporto` (con il **Calendar** esterno) |
| Segnala team | `segnalaTeam` | `LogicaSegnalazione` |

## Struttura
Il prefisso è `mE`, per non confonderlo con `mT` (membro del team) e `mS` (membro dello staff).

| Sottopackage | Contenuto |
|---|---|
| `mEBoundary/` | `MentoreBoundary`; `SistemaCalendar` (interfaccia verso il Calendar esterno) e `CalendarSimulato` |
| `mEControl/` | `LogicaSupporto`, `LogicaSegnalazione` |
| `mEEntity/` | `RichiestaSupportoDao`, `CallSupportoDao`, `SegnalazioneDao`, i rispettivi record e `StatoGestione` (`APERTA`, `GESTITA`) |

Le entità del supporto stanno qui anche se le usano il Membro del Team (che invia le richieste) e l'Organizzatore (che gestisce le segnalazioni): il Mentore è l'attore al centro di questi casi d'uso.

## Regole
**Proponi call**:
- il Mentore è assegnato all'hackathon della richiesta;
- l'hackathon è **in corso** (pattern State: `verificaSupporto`);
- la data della call è nel futuro ed entro la fine dell'hackathon;
- la richiesta è ancora aperta: l'aggiornamento a gestita è condizionato, quindi se due Mentori rispondono insieme ci riesce uno solo;
- la call viene prenotata sul Calendar, salvata in `call_supporto`, e i membri del team ricevono una notifica con data e link.

**Segnala team**:
- il Mentore è assegnato all'hackathon e il team è iscritto;
- l'hackathon non è concluso (pattern State: `verificaSegnalazione`);
- la descrizione non è vuota e non supera i 2000 caratteri;
- l'Organizzatore riceve una notifica.

## Sistema Calendar
`SistemaCalendar` è la Boundary verso il servizio esterno. Oggi la implementa `CalendarSimulato`, che scrive la prenotazione nel log e restituisce un link fittizio sul dominio riservato `.invalid`. Un calendario reale si collegherà con un adattatore che implementa la stessa interfaccia.

## Tabelle usate
`richiesta_supporto`, `call_supporto`, `segnalazione`, `moderatore`, `notifica` (create da `db/iterazione2.sql`).
