# Package `membroDelloStaff`

Responsabilità comuni al **Membro dello Staff**, cioè a tutte le sue specializzazioni: Mentore (classe `31`), Giudice (`32`), Organizzatore (`33`). Le responsabilità specifiche stanno nei package `organizzatore`, `giudice` e `mentore`.

## Responsabilità

| Caso d'uso | Boundary | Control |
|---|---|---|
| Consulta hackathon (tutti) | `elencaHackathon` | `utenteVisitatore.LogicaConsultazioneHackathon` |
| Visualizza hackathon assegnati | `visualizzaHackathonAssegnati` | `LogicaConsultazioneStaff` |
| Visualizza sottomissioni | `visualizzaSottomissioni` | `LogicaConsultazioneStaff` |

## Struttura
- `mSBoundary/MembroDelloStaffBoundary`: punto di ingresso comune allo staff.
- `mSControl/LogicaConsultazioneStaff`: consultazioni riservate allo staff; la usa anche `GiudiceBoundary`.
- `mSEntity/`: vuoto; i dati stanno nei package di componente `hackathon` e `sottomissione`.

## Regole
- Lo staff vede l'elenco di **tutti** gli hackathon, come il Visitatore.
- Le sottomissioni si vedono **solo** per gli hackathon a cui si è assegnati: come Organizzatore (`hackathon.organizzatore`), Giudice (`hackathon.giudice`) o Mentore (tabella `moderatore`). Il controllo è `VerificaRuolo.richiediStaffDelHackathon`.
- Ogni account dello staff ha un solo ruolo; Giudici e Mentori sono assegnati a un solo hackathon, l'Organizzatore a tutti quelli che crea.
