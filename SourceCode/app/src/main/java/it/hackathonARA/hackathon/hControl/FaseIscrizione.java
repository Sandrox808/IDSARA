package it.hackathonARA.hackathon.hControl;

import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;

import java.time.OffsetDateTime;

/**
 * Fase <b>in iscrizione</b>: è uno <b>State</b> concreto del pattern State.
 * <p>
 * I team possono iscriversi fino alla scadenza delle iscrizioni. Dopo la scadenza
 * l'Organizzatore può far partire l'hackathon.
 *
 * @bce Control
 */
public final class FaseIscrizione extends FaseHackathon {

    /**
     * Crea la fase. Si usa l'istanza unica restituita da {@link FaseHackathon#di}.
     *
     * @supporto Costruttore.
     */
    FaseIscrizione() {
    }

    /**
     * {@inheritDoc}
     *
     * @principale Pattern State: valore persistente della fase.
     * @return {@link StatoHackathon#IN_ISCRIZIONE}
     */
    @Override
    public StatoHackathon stato() {
        return StatoHackathon.IN_ISCRIZIONE;
    }

    /**
     * Consente l'iscrizione finché la scadenza delle iscrizioni non è passata.
     *
     * @principale Pattern State: operazione consentita in questa fase, UC Iscrivi team.
     * @param hackathon hackathon a cui iscriversi
     * @param adesso    data e ora attuali
     * @throws OperazioneNonConsentitaException se la scadenza delle iscrizioni è passata
     */
    @Override
    public void verificaIscrizione(HackathonPubblicoRecord hackathon, OffsetDateTime adesso) {
        if (!adesso.isBefore(hackathon.dataFineIscrizione())) {
            throw new OperazioneNonConsentitaException("La scadenza delle iscrizioni a questo hackathon è passata.");
        }
    }

    /**
     * Fa partire l'hackathon, ma solo dopo la scadenza delle iscrizioni: prima
     * toglierebbe ai team il tempo promesso per iscriversi.
     *
     * @principale Pattern State: transizione verso {@link FaseInCorso}, UC Avanza stato.
     * @param hackathon hackathon da far avanzare
     * @param adesso    data e ora attuali
     * @return la fase in corso
     * @throws OperazioneNonConsentitaException se le iscrizioni sono ancora aperte
     */
    @Override
    public FaseHackathon avanza(HackathonPubblicoRecord hackathon, OffsetDateTime adesso) {
        if (adesso.isBefore(hackathon.dataFineIscrizione())) {
            throw new OperazioneNonConsentitaException(
                    "L'hackathon non può partire prima della scadenza delle iscrizioni ("
                            + hackathon.dataFineIscrizione() + ").");
        }
        return FaseHackathon.di(StatoHackathon.IN_CORSO);
    }
}
