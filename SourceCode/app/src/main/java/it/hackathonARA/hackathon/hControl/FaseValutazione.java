package it.hackathonARA.hackathon.hControl;

import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;

import java.time.OffsetDateTime;

/**
 * Fase <b>in valutazione</b>: è uno <b>State</b> concreto del pattern State.
 * <p>
 * Il Giudice valuta le sottomissioni. Da qui non si avanza con il comando
 * "avanza stato": l'hackathon si conclude solo con la proclamazione del vincitore.
 *
 * @bce Control
 */
public final class FaseValutazione extends FaseHackathon {

    /**
     * Crea la fase. Si usa l'istanza unica restituita da {@link FaseHackathon#di}.
     *
     * @supporto Costruttore.
     */
    FaseValutazione() {
    }

    /**
     * {@inheritDoc}
     *
     * @principale Pattern State: valore persistente della fase.
     * @return {@link StatoHackathon#IN_VALUTAZIONE}
     */
    @Override
    public StatoHackathon stato() {
        return StatoHackathon.IN_VALUTAZIONE;
    }

    /**
     * Consente la valutazione delle sottomissioni.
     *
     * @principale Pattern State: operazione consentita in questa fase, UC Valuta sottomissione.
     */
    @Override
    public void verificaValutazione() {
        // Consentita.
    }

    /**
     * Vieta l'avanzamento semplice: senza un vincitore l'hackathon non può dirsi concluso.
     *
     * @principale Pattern State: transizione vietata, UC Avanza stato.
     * @param hackathon hackathon da far avanzare
     * @param adesso    data e ora attuali
     * @return mai: lancia sempre un'eccezione
     * @throws OperazioneNonConsentitaException sempre, con l'indicazione di proclamare il vincitore
     */
    @Override
    public FaseHackathon avanza(HackathonPubblicoRecord hackathon, OffsetDateTime adesso) {
        throw new OperazioneNonConsentitaException(
                "L'hackathon si conclude proclamando il vincitore, non con l'avanzamento di stato.");
    }

    /**
     * Conclude l'hackathon: è l'unica transizione possibile da questa fase.
     *
     * @principale Pattern State: transizione verso {@link FaseConclusa}, UC Proclama vincitore.
     * @return la fase conclusa
     */
    @Override
    public FaseHackathon concludi() {
        return FaseHackathon.di(StatoHackathon.CONCLUSO);
    }
}
