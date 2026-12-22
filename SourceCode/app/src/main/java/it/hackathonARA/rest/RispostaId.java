package it.hackathonARA.rest;

/**
 * Corpo JSON della risposta a una creazione che restituisce solo l'id, per esempio
 * {@code {"id": 12}}. La usano invito, richiesta di supporto e segnalazione.
 *
 * @param id id generato dal database
 * @bce Boundary
 */
public record RispostaId(int id) {
}
