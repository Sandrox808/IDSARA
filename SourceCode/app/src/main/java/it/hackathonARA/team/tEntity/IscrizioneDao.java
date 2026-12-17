package it.hackathonARA.team.tEntity;

import it.hackathonARA.hackathon.hEntity.StatoHackathon;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.OptionalInt;

/**
 * Data Access Object per la tabella {@code iscrizione}, che collega un team a un hackathon.
 *
 * @bce Entity
 */
@Repository
public class IscrizioneDao {

    private final JdbcClient jdbc;

    /**
     * Crea il DAO. Il {@link JdbcClient} è fornito da Spring.
     *
     * @supporto Costruttore.
     * @param jdbc client JDBC collegato al database
     */
    public IscrizioneDao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Verifica se un team è iscritto a un hackathon.
     *
     * @principale Entity, UC Iscrivi team, Invia sottomissione, Aggiorna sottomissione.
     * @param idTeam      id del team
     * @param idHackathon id dell'hackathon
     * @return {@code true} se l'iscrizione esiste
     */
    public boolean esiste(int idTeam, int idHackathon) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM iscrizione WHERE id_team = :idTeam AND id_hackathon = :idHackathon)")
                .param("idTeam", idTeam)
                .param("idHackathon", idHackathon)
                .query(Boolean.class)
                .single();
    }

    /**
     * Iscrive un team a un hackathon.
     *
     * @principale Entity, UC Iscrivi team.
     * @param idTeam      id del team
     * @param idHackathon id dell'hackathon
     * @throws org.springframework.dao.DuplicateKeyException se il team è già iscritto
     */
    public void inserisci(int idTeam, int idHackathon) {
        jdbc.sql("INSERT INTO iscrizione (id_team, id_hackathon) VALUES (:idTeam, :idHackathon)")
                .param("idTeam", idTeam)
                .param("idHackathon", idHackathon)
                .update();
    }

    /**
     * Restituisce il limite di membri che il team deve rispettare: la dimensione
     * massima più piccola tra gli hackathon non conclusi a cui è iscritto.
     *
     * @principale Entity, UC Invita utente, Accetta invito.
     * @param idTeam id del team
     * @return il limite, oppure vuoto se il team non è iscritto a nessun hackathon attivo
     */
    public OptionalInt limiteDimensioneTeam(int idTeam) {
        // COALESCE trasforma "nessuna riga" in 0: un valore che non può essere un limite reale,
        // perché il vincolo hackathon_dimensione_team_massima_check impone un valore maggiore di 0.
        int limite = jdbc.sql("""
                        SELECT COALESCE(MIN(h.dimensione_team_massima), 0)
                        FROM iscrizione i
                        JOIN hackathon h ON h.id = i.id_hackathon
                        WHERE i.id_team = :idTeam AND h.stato <> :concluso
                        """)
                .param("idTeam", idTeam)
                .param("concluso", StatoHackathon.CONCLUSO.name())
                .query(Integer.class)
                .single();
        return limite == 0 ? OptionalInt.empty() : OptionalInt.of(limite);
    }
}
