package it.hackathonARA.condiviso.eccezioni;

/**
 * I dati inseriti non rispettano il formato richiesto: campo vuoto, testo troppo
 * lungo, mail non valida, identificativo non positivo.
 * <p>
 * Corrisponderà al codice HTTP 400 (Bad Request).
 */
public class DatiNonValidiException extends HackHubException {

    /**
     * Crea l'eccezione.
     *
     * @supporto Costruttore.
     * @param messaggio descrizione del dato non valido, mostrata all'utente
     */
    public DatiNonValidiException(String messaggio) {
        super(messaggio);
    }
}
