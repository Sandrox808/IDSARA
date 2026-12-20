package it.hackathonARA.mentore.mEEntity;

/**
 * Stato di una richiesta di supporto o di una segnalazione. Il valore è salvato
 * come testo nelle colonne {@code stato} delle tabelle {@code richiesta_supporto}
 * e {@code segnalazione}.
 *
 * @bce Entity
 */
public enum StatoGestione {
    /** In attesa che qualcuno se ne occupi. */
    APERTA,
    /** Presa in carico: call proposta dal Mentore o segnalazione gestita dall'Organizzatore. */
    GESTITA
}
