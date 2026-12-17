package it.hackathonARA.condiviso.eccezioni;

/**
 * Mail o password errate durante l'accesso.
 * <p>
 * Il messaggio non specifica quale dei due dati è sbagliato, così non rivela
 * quali mail sono registrate. Corrisponderà al codice HTTP 401 (Unauthorized).
 */
public class CredenzialiNonValideException extends HackHubException {

    /**
     * Crea l'eccezione.
     *
     * @supporto Costruttore.
     * @param messaggio descrizione dell'errore, mostrata all'utente
     */
    public CredenzialiNonValideException(String messaggio) {
        super(messaggio);
    }
}
