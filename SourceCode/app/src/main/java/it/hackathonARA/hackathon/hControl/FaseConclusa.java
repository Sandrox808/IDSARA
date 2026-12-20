package it.hackathonARA.hackathon.hControl;

import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;

/**
 * Fase <b>conclusa</b>: è uno <b>State</b> concreto del pattern State.
 * <p>
 * Il vincitore è stato proclamato: l'hackathon resta consultabile, ma non si può
 * più modificare. È l'unica fase che vieta anche l'aggiunta di Mentori.
 *
 * @bce Control
 */
public final class FaseConclusa extends FaseHackathon {

    /**
     * Crea la fase. Si usa l'istanza unica restituita da {@link FaseHackathon#di}.
     *
     * @supporto Costruttore.
     */
    FaseConclusa() {
    }

    /**
     * {@inheritDoc}
     *
     * @principale Pattern State: valore persistente della fase.
     * @return {@link StatoHackathon#CONCLUSO}
     */
    @Override
    public StatoHackathon stato() {
        return StatoHackathon.CONCLUSO;
    }

    /**
     * Vieta l'aggiunta di Mentori a un hackathon concluso.
     *
     * @principale Pattern State: operazione vietata in questa fase, UC Aggiungi mentore.
     * @throws OperazioneNonConsentitaException sempre
     */
    @Override
    public void verificaAggiuntaMentore() {
        throw vietata("Non si possono aggiungere Mentori a un hackathon concluso");
    }

    /**
     * Un hackathon concluso non accetta più segnalazioni.
     *
     * @principale Pattern State: operazione vietata in questa fase, UC Segnala team.
     */
    @Override
    public void verificaSegnalazione() {
        throw vietata("Non si possono segnalare team di un hackathon concluso");
    }
}
