package it.hackathonARA.condiviso.eccezioni;

/**
 * Eccezione base di HackHub: tutte le eccezioni di dominio la estendono.
 * <p>
 * Il messaggio è pensato per essere mostrato all'utente. Nelle API REST il gestore
 * {@link it.hackathonARA.rest.GestoreErrori} intercetta questa classe e trasforma
 * ogni sottoclasse nel codice HTTP corretto.
 */
public abstract class HackHubException extends RuntimeException {

    /**
     * Crea l'eccezione con un messaggio leggibile dall'utente.
     *
     * @supporto Costruttore.
     * @param messaggio descrizione dell'errore, mostrata all'utente
     */
    protected HackHubException(String messaggio) {
        super(messaggio);
    }
}
