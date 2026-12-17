package it.hackathonARA.utenteRegistrato.uREntity;

import it.hackathonARA.condiviso.ClasseUtente;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Data Access Object per la tabella {@code utente}.
 * <p>
 * Gli id non si calcolano nel codice: la colonna {@code id} è {@code IDENTITY}, quindi
 * il database genera il valore e lo restituisce con {@code RETURNING id}. Così due
 * registrazioni contemporanee non possono mai ricevere lo stesso id.
 *
 * @bce Entity
 */
@Repository
public class UtenteDao {

    /** Trasforma una riga della tabella {@code utente} in un {@link UtenteRecord}. */
    private static final RowMapper<UtenteRecord> MAPPER = (rs, numeroRiga) -> new UtenteRecord(
            rs.getInt("id"),
            ClasseUtente.daCodice(rs.getInt("class")),
            rs.getString("nome"),
            rs.getString("nome_pubblico"),
            rs.getString("mail"),
            rs.getString("password"));

    private final JdbcClient jdbc;

    /**
     * Crea il DAO. Il {@link JdbcClient} è fornito da Spring.
     *
     * @supporto Costruttore.
     * @param jdbc client JDBC collegato al database
     */
    public UtenteDao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Inserisce un nuovo utente e restituisce l'id generato dal database.
     *
     * @principale Entity, UC Registrazione.
     * @param classe       specializzazione iniziale dell'utente
     * @param nome         nome reale
     * @param nomePubblico nome mostrato agli altri utenti
     * @param mail         mail già normalizzata in minuscolo
     * @param password     password scelta dall'utente
     * @return l'id assegnato al nuovo utente
     * @throws org.springframework.dao.DuplicateKeyException se la mail è già registrata
     */
    public int inserisci(ClasseUtente classe, String nome, String nomePubblico, String mail, String password) {
        return jdbc.sql("""
                        INSERT INTO utente (class, nome, nome_pubblico, mail, password)
                        VALUES (:classe, :nome, :nomePubblico, :mail, :password)
                        RETURNING id
                        """)
                .param("classe", classe.codice())
                .param("nome", nome)
                .param("nomePubblico", nomePubblico)
                .param("mail", mail)
                .param("password", password)
                .query(Integer.class)
                .single();
    }

    /**
     * Verifica se una mail è già usata da un account.
     *
     * @principale Entity, UC Registrazione.
     * @param mail mail da cercare, già normalizzata in minuscolo
     * @return {@code true} se esiste un utente con questa mail
     */
    public boolean esisteMail(String mail) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM utente WHERE mail = :mail)")
                .param("mail", mail)
                .query(Boolean.class)
                .single();
    }

    /**
     * Cerca un utente per mail.
     *
     * @principale Entity, UC Accesso, Invita utente.
     * @param mail mail da cercare, già normalizzata in minuscolo
     * @return l'utente trovato, oppure vuoto se la mail non è registrata
     */
    public Optional<UtenteRecord> trovaPerMail(String mail) {
        return jdbc.sql("SELECT id, class, nome, nome_pubblico, mail, password FROM utente WHERE mail = :mail")
                .param("mail", mail)
                .query(MAPPER)
                .optional();
    }

    /**
     * Cerca un utente per id.
     *
     * @principale Entity, usato da tutti i casi d'uso per verificare il ruolo.
     * @param idUtente id dell'utente
     * @return l'utente trovato, oppure vuoto se non esiste
     */
    public Optional<UtenteRecord> trovaPerId(int idUtente) {
        return jdbc.sql("SELECT id, class, nome, nome_pubblico, mail, password FROM utente WHERE id = :id")
                .param("id", idUtente)
                .query(MAPPER)
                .optional();
    }

    /**
     * Cambia la classe di un utente, per esempio da Registrato a Membro del Team.
     *
     * @principale Entity, UC Crea team, Accetta invito.
     * @param idUtente id dell'utente
     * @param classe   nuova classe
     */
    public void aggiornaClasse(int idUtente, ClasseUtente classe) {
        jdbc.sql("UPDATE utente SET class = :classe WHERE id = :id")
                .param("classe", classe.codice())
                .param("id", idUtente)
                .update();
    }
}
