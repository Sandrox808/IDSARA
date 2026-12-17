package it.hackathonARA.condiviso.eccezioni;

/**
 * L'elemento richiesto (utente, team, hackathon, invito, sottomissione) non esiste,
 * oppure non è visibile a chi lo richiede.
 * <p>
 * Corrisponderà al codice HTTP 404 (Not Found).
 */
public class RisorsaNonTrovataException extends HackHubException {

    /**
     * Crea l'eccezione.
     *
     * @supporto Costruttore.
     * @param messaggio descrizione dell'elemento mancante, mostrata all'utente
     */
    public RisorsaNonTrovataException(String messaggio) {
        super(messaggio);
    }
}
