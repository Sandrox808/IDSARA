package it.hackathonARA.hackathon.hControl;

/**
 * Chi vuole essere avvisato degli aggiornamenti di un hackathon: è l'<b>Observer</b>
 * del pattern <b>Observer</b>.
 * <p>
 * Il soggetto ({@link NotificatoreHackathon}) chiama {@link #aggiorna} su tutti gli
 * osservatori registrati. Le implementazioni Spring ({@code @Component}) vengono
 * registrate automaticamente all'avvio; altre si possono registrare a mano con
 * {@link NotificatoreHackathon#registra}.
 * <p>
 * Gli osservatori sono chiamati dentro la transazione dell'operazione che ha generato
 * l'evento: se un osservatore fallisce, l'operazione viene annullata.
 *
 * @bce Control
 */
public interface OsservatoreHackathon {

    /**
     * Reagisce a un aggiornamento dell'hackathon. Un osservatore può ignorare i tipi
     * di evento che non gli interessano.
     *
     * @principale Pattern Observer: notifica dell'aggiornamento.
     * @param evento aggiornamento avvenuto
     */
    void aggiorna(EventoHackathon evento);
}
