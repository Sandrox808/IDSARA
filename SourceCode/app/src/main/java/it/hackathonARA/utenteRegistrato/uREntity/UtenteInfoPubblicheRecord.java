package it.hackathonARA.utenteRegistrato.uREntity;

import it.hackathonARA.condiviso.ClasseUtente;

/**
 * Dati di un utente che si possono restituire al client: tutto tranne nome reale e password.
 *
 * @param id           identificativo dell'utente
 * @param classe       specializzazione dell'utente, utile al client per mostrare le funzioni disponibili
 * @param nomePubblico nome mostrato agli altri utenti
 * @param mail         mail dell'utente
 * @bce Entity
 */
public record UtenteInfoPubblicheRecord(int id, ClasseUtente classe, String nomePubblico, String mail) {
}
