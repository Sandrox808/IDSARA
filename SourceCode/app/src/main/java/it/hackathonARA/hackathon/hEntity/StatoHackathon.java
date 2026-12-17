package it.hackathonARA.hackathon.hEntity;

/**
 * I quattro stati del ciclo di vita di un hackathon.
 * <p>
 * I nomi coincidono con i valori ammessi dal vincolo {@code hackathon_stato_check}
 * della colonna {@code hackathon.stato}.
 *
 * @bce Entity
 */
public enum StatoHackathon {

    /** I team possono iscriversi, fino alla data di fine iscrizioni. */
    IN_ISCRIZIONE,

    /** L'hackathon è in svolgimento: i team iscritti inviano e aggiornano le sottomissioni. */
    IN_CORSO,

    /** Il Giudice valuta le sottomissioni. */
    IN_VALUTAZIONE,

    /** L'Organizzatore ha proclamato il team vincitore. */
    CONCLUSO
}
