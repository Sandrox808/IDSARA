package it.hackathonARA.utenteRegistrato.uREntity;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Data Access Object per la tabella {@code notifica}.
 * <p>
 * La CLI non riceve messaggi in tempo reale: chiede le notifiche quando l'utente
 * le vuole leggere. Per questo gli osservatori dell'hackathon le salvano qui
 * invece di inviarle direttamente.
 *
 * @bce Entity
 */
@Repository
public class NotificaDao {

    private final JdbcClient jdbc;

    /**
     * Crea il DAO. Il {@link JdbcClient} è fornito da Spring.
     *
     * @supporto Costruttore.
     * @param jdbc client JDBC collegato al database
     */
    public NotificaDao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Scrive la stessa notifica a tutti i membri dei team iscritti a un hackathon,
     * con un'unica istruzione SQL.
     *
     * @principale Entity, osservatori dell'hackathon (UC Avanza stato, Proclama vincitore).
     * @param idHackathon id dell'hackathon
     * @param messaggio   testo della notifica
     * @return il numero di notifiche scritte
     */
    public int notificaMembriIscritti(int idHackathon, String messaggio) {
        return jdbc.sql("""
                        INSERT INTO notifica (id_destinatario, id_hackathon, messaggio)
                        SELECT mt.id_utente, :idHackathon, :messaggio
                        FROM iscrizione i
                        JOIN membri_team mt ON mt.id_team = i.id_team
                        WHERE i.id_hackathon = :idHackathon
                        """)
                .param("idHackathon", idHackathon)
                .param("messaggio", messaggio)
                .update();
    }

    /**
     * Scrive la stessa notifica a tutti i membri di un team.
     *
     * @principale Entity, osservatori dell'hackathon (UC Proclama vincitore).
     * @param idTeam      id del team
     * @param idHackathon id dell'hackathon a cui si riferisce
     * @param messaggio   testo della notifica
     * @return il numero di notifiche scritte
     */
    public int notificaMembriTeam(int idTeam, int idHackathon, String messaggio) {
        return jdbc.sql("""
                        INSERT INTO notifica (id_destinatario, id_hackathon, messaggio)
                        SELECT mt.id_utente, :idHackathon, :messaggio
                        FROM membri_team mt
                        WHERE mt.id_team = :idTeam
                        """)
                .param("idHackathon", idHackathon)
                .param("messaggio", messaggio)
                .param("idTeam", idTeam)
                .update();
    }

    /**
     * Scrive una notifica a tutti i Mentori di un hackathon, per esempio quando arriva una richiesta di supporto.
     *
     * @supporto Scrittura.
     * @param idHackathon id dell'hackathon
     * @param messaggio   testo della notifica
     * @return il numero di notifiche scritte
     */
    public int notificaMentori(int idHackathon, String messaggio) {
        return jdbc.sql("""
                        INSERT INTO notifica (id_destinatario, id_hackathon, messaggio)
                        SELECT m.id_utente, :idHackathon, :messaggio
                        FROM moderatore m
                        WHERE m.id_hackathon = :idHackathon
                        """)
                .param("idHackathon", idHackathon)
                .param("messaggio", messaggio)
                .update();
    }

    /**
     * Scrive una notifica a un singolo utente, per esempio all'Organizzatore che riceve una segnalazione.
     *
     * @supporto Scrittura.
     * @param idDestinatario id dell'utente che riceve la notifica
     * @param idHackathon    hackathon a cui si riferisce
     * @param messaggio      testo della notifica
     */
    public void notificaUtente(int idDestinatario, int idHackathon, String messaggio) {
        jdbc.sql("""
                        INSERT INTO notifica (id_destinatario, id_hackathon, messaggio)
                        VALUES (:idDestinatario, :idHackathon, :messaggio)
                        """)
                .param("idDestinatario", idDestinatario)
                .param("idHackathon", idHackathon)
                .param("messaggio", messaggio)
                .update();
    }

    /**
     * Elenca le notifiche di un utente, dalla più recente.
     *
     * @principale Entity, UC Visualizza notifiche.
     * @param idUtente id dell'utente
     * @return le notifiche, lista vuota se non ne ha
     */
    public List<NotificaRecord> elencaPerDestinatario(int idUtente) {
        return jdbc.sql("""
                        SELECT id, id_hackathon, messaggio, letta, data_creazione
                        FROM notifica
                        WHERE id_destinatario = :idUtente
                        ORDER BY data_creazione DESC, id DESC
                        """)
                .param("idUtente", idUtente)
                .query((rs, numeroRiga) -> new NotificaRecord(
                        rs.getInt("id"),
                        rs.getObject("id_hackathon", Integer.class),
                        rs.getString("messaggio"),
                        rs.getBoolean("letta"),
                        rs.getObject("data_creazione", OffsetDateTime.class)))
                .list();
    }

    /**
     * Segna come lette tutte le notifiche di un utente.
     *
     * @principale Entity, UC Visualizza notifiche.
     * @param idUtente id dell'utente
     */
    public void segnaComeLette(int idUtente) {
        jdbc.sql("UPDATE notifica SET letta = true WHERE id_destinatario = :idUtente AND NOT letta")
                .param("idUtente", idUtente)
                .update();
    }
}
