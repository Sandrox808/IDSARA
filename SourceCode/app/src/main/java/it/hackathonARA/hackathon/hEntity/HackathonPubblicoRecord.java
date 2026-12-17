package it.hackathonARA.hackathon.hEntity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Informazioni pubbliche di un hackathon, visibili a tutti, anche al Visitatore.
 * <p>
 * Scelta di progetto: sono pubbliche le informazioni utili a decidere se partecipare.
 * Regolamento, staff e vincitore sono riservati agli utenti registrati
 * (vedi {@link HackathonDettaglioRecord}).
 *
 * @param id                    identificativo dell'hackathon
 * @param nome                  nome dell'hackathon
 * @param stato                 stato attuale del ciclo di vita
 * @param dataInizio            data e ora di inizio
 * @param dataFineIscrizione    scadenza delle iscrizioni dei team
 * @param dataFine              data e ora di fine, che è anche la scadenza delle sottomissioni
 * @param luogo                 luogo di svolgimento
 * @param premio                premio in denaro, in euro
 * @param dimensioneTeamMassima numero massimo di membri per team
 * @bce Entity
 */
public record HackathonPubblicoRecord(
        int id,
        String nome,
        StatoHackathon stato,
        OffsetDateTime dataInizio,
        OffsetDateTime dataFineIscrizione,
        OffsetDateTime dataFine,
        String luogo,
        BigDecimal premio,
        int dimensioneTeamMassima) {
}
