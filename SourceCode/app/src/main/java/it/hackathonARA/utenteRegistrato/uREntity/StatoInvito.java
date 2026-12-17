package it.hackathonARA.utenteRegistrato.uREntity;

/**
 * Stati di un invito a unirsi a un team.
 * <p>
 * I nomi coincidono con i valori ammessi dalla colonna {@code invito.stato}.
 *
 * @bce Entity
 */
public enum StatoInvito {

    /** L'invito è stato inviato e attende la risposta del destinatario. */
    IN_ATTESA,

    /** Il destinatario ha accettato ed è entrato nel team. */
    ACCETTATO,

    /** Il destinatario ha rifiutato l'invito. */
    RIFIUTATO,

    /** L'invito non è più valido perché il destinatario è entrato in un altro team. */
    ANNULLATO
}
