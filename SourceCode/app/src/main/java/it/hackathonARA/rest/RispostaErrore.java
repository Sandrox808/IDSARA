package it.hackathonARA.rest;

/**
 * Corpo JSON di ogni risposta di errore delle API, per esempio
 * {@code {"stato": 403, "errore": "Operazione riservata agli Organizzatori."}}.
 * <p>
 * La CLI mostra all'utente il campo {@code errore} così com'è.
 *
 * @param stato  codice HTTP, ripetuto nel corpo per comodità del client
 * @param errore messaggio leggibile dall'utente
 * @bce Boundary
 */
public record RispostaErrore(int stato, String errore) {
}
