package it.hackathonARA.utenteRegistrato.uREntity;

import it.hackathonARA.condiviso.ClasseUtente;

/**
 * Riga completa della tabella {@code utente}, password compresa.
 * <p>
 * Si usa solo all'interno del backend: verso l'esterno si restituisce sempre
 * {@link UtenteInfoPubblicheRecord}, che non contiene la password.
 *
 * @param id           identificativo generato dal database
 * @param classe       specializzazione dell'utente (colonna {@code class})
 * @param nome         nome reale dell'utente
 * @param nomePubblico nome mostrato agli altri utenti
 * @param mail         mail usata per l'accesso, salvata in minuscolo
 * @param password     password dell'utente (per ora salvata in chiaro)
 * @bce Entity
 */
public record UtenteRecord(
        int id,
        ClasseUtente classe,
        String nome,
        String nomePubblico,
        String mail,
        String password) {

    /**
     * Restituisce i dati dell'utente che si possono mostrare, senza la password.
     *
     * @supporto Conversione.
     * @return le informazioni pubbliche dell'utente
     */
    public UtenteInfoPubblicheRecord informazioniPubbliche() {
        return new UtenteInfoPubblicheRecord(id, classe, nomePubblico, mail);
    }

    /**
     * Rappresentazione testuale che nasconde la password, così non finisce nei log.
     *
     * @supporto Rappresentazione testuale.
     * @return i dati dell'utente con la password oscurata
     */
    @Override
    public String toString() {
        return "UtenteRecord[id=" + id + ", classe=" + classe + ", nome=" + nome
                + ", nomePubblico=" + nomePubblico + ", mail=" + mail + ", password=***]";
    }
}
