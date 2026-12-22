package it.hackathonARA.condiviso;

import java.util.Arrays;

/**
 * Codici numerici salvati nella colonna {@code class} della tabella {@code utente}.
 * <p>
 * Ogni codice identifica la specializzazione dell'utente, secondo la tabella
 * "Specializzazione degli utenti" degli appunti: la decina indica la famiglia
 * (1 = utente registrato, 2 = team, 3 = staff), l'unità il ruolo specifico.
 * Usare l'enum al posto dei numeri evita di scrivere "10" o "20" sparsi nel codice.
 *
 * @bce Entity
 */
public enum ClasseUtente {

    /** Utente non autenticato: non viene mai salvato nel database. */
    VISITATORE(0),

    /** Utente registrato che non appartiene a nessun team. */
    REGISTRATO(10),

    /** Utente registrato che appartiene a un team. */
    MEMBRO_DEL_TEAM(20),

    /** Membro dello staff con ruolo di Mentore. */
    MENTORE(31),

    /** Membro dello staff con ruolo di Giudice. */
    GIUDICE(32),

    /** Membro dello staff con ruolo di Organizzatore. */
    ORGANIZZATORE(33);

    private final int codice;

    /**
     * Associa la costante al suo codice nella colonna <code>utente.class</code>.
     *
     * @supporto Costruttore.
     * @param codice valore salvato nel database
     */
    ClasseUtente(int codice) {
        this.codice = codice;
    }

    /**
     * Restituisce il codice numerico da salvare nella colonna {@code class}.
     *
     * @supporto Conversione da enum a colonna {@code class}.
     * @return il codice della classe
     */
    public int codice() {
        return codice;
    }

    /**
     * Indica se la classe appartiene allo staff: la decina dei codici dello staff è 3.
     *
     * @supporto Controllo del ruolo.
     * @return {@code true} per Mentore, Giudice e Organizzatore
     */
    public boolean isStaff() {
        return codice / 10 == 3;
    }

    /**
     * Converte il codice letto dal database nella classe corrispondente.
     *
     * @supporto Conversione da colonna {@code class} a enum.
     * @param codice valore della colonna {@code class}
     * @return la classe corrispondente al codice
     * @throws IllegalArgumentException se il codice non corrisponde a nessuna classe
     */
    public static ClasseUtente daCodice(int codice) {
        return Arrays.stream(values())
                .filter(classe -> classe.codice == codice)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Codice classe sconosciuto: " + codice));
    }
}
