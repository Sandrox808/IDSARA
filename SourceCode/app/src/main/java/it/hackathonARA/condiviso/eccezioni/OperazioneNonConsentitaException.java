package it.hackathonARA.condiviso.eccezioni;

/**
 * L'operazione viola una regola della piattaforma: ruolo non adatto, scadenza
 * superata, stato dell'hackathon sbagliato, dato già esistente (mail, nome del team,
 * iscrizione).
 * <p>
 * Corrisponderà al codice HTTP 403 (Forbidden) o 409 (Conflict).
 */
public class OperazioneNonConsentitaException extends HackHubException {

    /**
     * Crea l'eccezione.
     *
     * @supporto Costruttore.
     * @param messaggio regola violata, mostrata all'utente
     */
    public OperazioneNonConsentitaException(String messaggio) {
        super(messaggio);
    }
}
