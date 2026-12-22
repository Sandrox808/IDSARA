package it.hackathonARA.organizzatore.oRControl;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Dati inseriti dall'Organizzatore per creare un hackathon, così come arrivano dal client.
 * <p>
 * Non sono ancora controllati: possono contenere valori mancanti o incoerenti.
 * Diventano un {@link it.hackathonARA.hackathon.hEntity.NuovoHackathon} valido solo
 * passando dal Builder. Nelle API REST arriva dal corpo JSON della richiesta di creazione.
 * <p>
 * Giudice e Mentori si indicano per mail, come negli inviti ai team: l'Organizzatore
 * conosce la mail dei colleghi, non il loro id.
 *
 * @param nome                  nome dell'hackathon (obbligatorio)
 * @param regolamento           regolamento (facoltativo)
 * @param dataFineIscrizione    scadenza delle iscrizioni (obbligatoria)
 * @param dataInizio            data e ora di inizio (obbligatoria)
 * @param dataFine              data e ora di fine (obbligatoria)
 * @param luogo                 luogo di svolgimento (facoltativo)
 * @param premio                premio in denaro in euro (obbligatorio, maggiore di zero)
 * @param dimensioneTeamMassima numero massimo di membri per team (obbligatorio, almeno 1)
 * @param mailGiudice           mail dell'utente scelto come Giudice (obbligatoria)
 * @param mailMentori           mail degli utenti scelti come Mentori (almeno una)
 * @bce Control
 */
public record DatiNuovoHackathon(
        String nome,
        String regolamento,
        OffsetDateTime dataFineIscrizione,
        OffsetDateTime dataInizio,
        OffsetDateTime dataFine,
        String luogo,
        BigDecimal premio,
        int dimensioneTeamMassima,
        String mailGiudice,
        List<String> mailMentori) {
}
