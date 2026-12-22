package it.hackathonARA.hackathon.hControl;

import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;

import java.time.OffsetDateTime;

/**
 * Fase <b>in corso</b>: è uno <b>State</b> concreto del pattern State.
 * <p>
 * I team iscritti inviano e aggiornano la sottomissione fino alla data di fine,
 * che la traccia chiama "scadenza prevista". Dopo la data di fine l'Organizzatore
 * può aprire la valutazione.
 *
 * @bce Control
 */
public final class FaseInCorso extends FaseHackathon {

    /**
     * Crea la fase. Si usa l'istanza unica restituita da {@link FaseHackathon#di}.
     *
     * @supporto Costruttore.
     */
    FaseInCorso() {
    }

    /**
     * {@inheritDoc}
     *
     * @principale Pattern State: valore persistente della fase.
     * @return {@link StatoHackathon#IN_CORSO}
     */
    @Override
    public StatoHackathon stato() {
        return StatoHackathon.IN_CORSO;
    }

    /**
     * Consente invio e aggiornamento della sottomissione fino alla data di fine.
     *
     * @principale Pattern State: operazione consentita in questa fase, UC Invia e Aggiorna sottomissione.
     * @param hackathon hackathon della sottomissione
     * @param adesso    data e ora attuali
     * @throws OperazioneNonConsentitaException se la data di fine è passata
     */
    @Override
    public void verificaConsegna(HackathonPubblicoRecord hackathon, OffsetDateTime adesso) {
        if (adesso.isAfter(hackathon.dataFine())) {
            throw new OperazioneNonConsentitaException("La scadenza per la consegna è passata.");
        }
    }

    /**
     * Durante l'hackathon i team possono chiedere supporto e i Mentori proporre call.
     *
     * @principale Pattern State: operazione consentita in questa fase, UC Invia richiesta di supporto e Proponi call.
     */
    @Override
    public void verificaSupporto() {
        // Consentito.
    }

    /**
     * Apre la valutazione, ma solo dopo la data di fine: prima toglierebbe ai team
     * il tempo per consegnare.
     *
     * @principale Pattern State: transizione verso {@link FaseValutazione}, UC Avanza stato.
     * @param hackathon hackathon da far avanzare
     * @param adesso    data e ora attuali
     * @return la fase di valutazione
     * @throws OperazioneNonConsentitaException se la data di fine non è ancora passata
     */
    @Override
    public FaseHackathon avanza(HackathonPubblicoRecord hackathon, OffsetDateTime adesso) {
        if (!adesso.isAfter(hackathon.dataFine())) {
            throw new OperazioneNonConsentitaException(
                    "La valutazione non può iniziare prima della fine dell'hackathon (" + hackathon.dataFine() + ").");
        }
        return FaseHackathon.di(StatoHackathon.IN_VALUTAZIONE);
    }
}
