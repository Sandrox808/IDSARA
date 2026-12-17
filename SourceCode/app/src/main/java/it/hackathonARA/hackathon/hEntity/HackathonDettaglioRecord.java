package it.hackathonARA.hackathon.hEntity;

import java.util.List;

/**
 * Tutte le informazioni di un hackathon, visibili solo agli utenti registrati.
 *
 * @param informazioniPubbliche informazioni visibili anche al Visitatore
 * @param regolamento           testo del regolamento, può essere {@code null}
 * @param giudice               nome pubblico del Giudice, {@code null} se non ancora assegnato
 * @param mentori               nomi pubblici dei Mentori, lista vuota se non ce ne sono
 * @param teamVincitore         nome del team vincitore, {@code null} finché non viene proclamato
 * @bce Entity
 */
public record HackathonDettaglioRecord(
        HackathonPubblicoRecord informazioniPubbliche,
        String regolamento,
        String giudice,
        List<String> mentori,
        String teamVincitore) {
}
