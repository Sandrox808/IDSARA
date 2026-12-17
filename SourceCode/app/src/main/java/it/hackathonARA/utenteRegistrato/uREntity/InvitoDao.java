package it.hackathonARA.utenteRegistrato.uREntity;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object per la tabella {@code invito} (creata da {@code db/iterazione1.sql}).
 *
 * @bce Entity
 */
@Repository
public class InvitoDao {

    /** Lettura di un invito con il nome del team e il nome pubblico del mittente. */
    private static final String SELEZIONE = """
            SELECT i.id, i.id_team, t.nome_del_team, i.id_mittente, m.nome_pubblico AS nome_mittente,
                   i.id_destinatario, i.stato, i.data_creazione
            FROM invito i
            JOIN team t ON t.id = i.id_team
            JOIN utente m ON m.id = i.id_mittente
            """;

    /** Trasforma una riga del risultato in un {@link InvitoRecord}. */
    private static final RowMapper<InvitoRecord> MAPPER = (rs, numeroRiga) -> new InvitoRecord(
            rs.getInt("id"),
            rs.getInt("id_team"),
            rs.getString("nome_del_team"),
            rs.getInt("id_mittente"),
            rs.getString("nome_mittente"),
            rs.getInt("id_destinatario"),
            StatoInvito.valueOf(rs.getString("stato")),
            rs.getObject("data_creazione", OffsetDateTime.class));

    private final JdbcClient jdbc;

    /**
     * Crea il DAO. Il {@link JdbcClient} è fornito da Spring.
     *
     * @supporto Costruttore.
     * @param jdbc client JDBC collegato al database
     */
    public InvitoDao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Inserisce un nuovo invito in attesa e restituisce l'id generato dal database.
     *
     * @principale Entity, UC Invita utente.
     * @param idTeam         id del team che invita
     * @param idMittente     id del membro che invia l'invito
     * @param idDestinatario id dell'utente invitato
     * @return l'id del nuovo invito
     * @throws org.springframework.dao.DuplicateKeyException se esiste già un invito in attesa
     *                                                       per lo stesso team e destinatario
     */
    public int inserisci(int idTeam, int idMittente, int idDestinatario) {
        return jdbc.sql("""
                        INSERT INTO invito (id_team, id_mittente, id_destinatario)
                        VALUES (:idTeam, :idMittente, :idDestinatario)
                        RETURNING id
                        """)
                .param("idTeam", idTeam)
                .param("idMittente", idMittente)
                .param("idDestinatario", idDestinatario)
                .query(Integer.class)
                .single();
    }

    /**
     * Cerca un invito per id.
     *
     * @principale Entity, UC Accetta invito, Rifiuta invito.
     * @param idInvito id dell'invito
     * @return l'invito trovato, oppure vuoto se non esiste
     */
    public Optional<InvitoRecord> trovaPerId(int idInvito) {
        return jdbc.sql(SELEZIONE + " WHERE i.id = :id")
                .param("id", idInvito)
                .query(MAPPER)
                .optional();
    }

    /**
     * Elenca gli inviti in attesa ricevuti da un utente, dal più recente.
     *
     * @principale Entity, UC Visualizza inviti.
     * @param idDestinatario id dell'utente invitato
     * @return gli inviti in attesa, lista vuota se non ce ne sono
     */
    public List<InvitoRecord> elencaInAttesaPerDestinatario(int idDestinatario) {
        return jdbc.sql(SELEZIONE + " WHERE i.id_destinatario = :id AND i.stato = :stato ORDER BY i.data_creazione DESC")
                .param("id", idDestinatario)
                .param("stato", StatoInvito.IN_ATTESA.name())
                .query(MAPPER)
                .list();
    }

    /**
     * Verifica se un team ha già un invito in attesa verso lo stesso utente.
     *
     * @principale Entity, UC Invita utente.
     * @param idTeam         id del team
     * @param idDestinatario id dell'utente invitato
     * @return {@code true} se esiste già un invito in attesa
     */
    public boolean esisteInAttesa(int idTeam, int idDestinatario) {
        return jdbc.sql("""
                        SELECT EXISTS (
                            SELECT 1 FROM invito
                            WHERE id_team = :idTeam AND id_destinatario = :idDestinatario AND stato = :stato)
                        """)
                .param("idTeam", idTeam)
                .param("idDestinatario", idDestinatario)
                .param("stato", StatoInvito.IN_ATTESA.name())
                .query(Boolean.class)
                .single();
    }

    /**
     * Cambia lo stato di un invito.
     *
     * @principale Entity, UC Accetta invito, Rifiuta invito.
     * @param idInvito id dell'invito
     * @param stato    nuovo stato
     */
    public void aggiornaStato(int idInvito, StatoInvito stato) {
        jdbc.sql("UPDATE invito SET stato = :stato WHERE id = :id")
                .param("stato", stato.name())
                .param("id", idInvito)
                .update();
    }

    /**
     * Annulla tutti gli inviti ancora in attesa ricevuti da un utente. Si usa quando
     * l'utente entra in un team, perché da quel momento non può accettarne altri.
     *
     * @principale Entity, UC Crea team, Accetta invito.
     * @param idDestinatario id dell'utente entrato in un team
     */
    public void annullaInAttesaPerDestinatario(int idDestinatario) {
        jdbc.sql("UPDATE invito SET stato = :annullato WHERE id_destinatario = :id AND stato = :inAttesa")
                .param("annullato", StatoInvito.ANNULLATO.name())
                .param("id", idDestinatario)
                .param("inAttesa", StatoInvito.IN_ATTESA.name())
                .update();
    }
}
