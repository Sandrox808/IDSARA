package it.hackathonARA.hackathon.hEntity;

import it.hackathonARA.condiviso.ClasseUtente;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object per la tabella {@code hackathon}.
 * <p>
 * Le letture servono a tutti gli attori; le scritture appartengono all'Organizzatore.
 *
 * @bce Entity
 */
@Repository
public class HackathonDao {

    /** Colonne lette per costruire un {@link HackathonPubblicoRecord}; la tabella ha alias {@code h}. */
    private static final String COLONNE_PUBBLICHE = """
            h.id, h.nome, h.stato, h.data_inizio, h.data_fine_iscrizione, h.data_fine,
            h.luogo, h.premio, h.dimensione_team_massima""";

    /** Trasforma una riga del risultato in un {@link HackathonPubblicoRecord}. */
    private static final RowMapper<HackathonPubblicoRecord> MAPPER_PUBBLICO = (rs, numeroRiga) ->
            new HackathonPubblicoRecord(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    StatoHackathon.valueOf(rs.getString("stato")),
                    rs.getObject("data_inizio", OffsetDateTime.class),
                    rs.getObject("data_fine_iscrizione", OffsetDateTime.class),
                    rs.getObject("data_fine", OffsetDateTime.class),
                    rs.getString("luogo"),
                    rs.getBigDecimal("premio"),
                    rs.getInt("dimensione_team_massima"));

    private final JdbcClient jdbc;

    /**
     * Crea il DAO. Il {@link JdbcClient} è fornito da Spring.
     *
     * @supporto Costruttore.
     * @param jdbc client JDBC collegato al database
     */
    public HackathonDao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Salva un nuovo hackathon con il suo Giudice. Lo stato iniziale {@code IN_ISCRIZIONE}
     * è il valore predefinito della colonna. I Mentori si salvano a parte, con
     * {@link ModeratoreDao#inserisci(int, int)}.
     *
     * @principale Entity, UC Crea hackathon.
     * @param hackathon hackathon costruito e validato dal Builder
     * @return l'id generato dal database
     * @throws org.springframework.dao.DuplicateKeyException se il Giudice giudica già un altro hackathon
     */
    public int inserisci(NuovoHackathon hackathon) {
        return jdbc.sql("""
                        INSERT INTO hackathon (nome, regolamento, data_fine_iscrizione, data_inizio, data_fine,
                                               luogo, premio, dimensione_team_massima, organizzatore, giudice)
                        VALUES (:nome, :regolamento, :dataFineIscrizione, :dataInizio, :dataFine,
                                :luogo, :premio, :dimensioneTeamMassima, :organizzatore, :giudice)
                        RETURNING id
                        """)
                .param("giudice", hackathon.idGiudice())
                .param("nome", hackathon.nome())
                .param("regolamento", hackathon.regolamento())
                .param("dataFineIscrizione", hackathon.dataFineIscrizione())
                .param("dataInizio", hackathon.dataInizio())
                .param("dataFine", hackathon.dataFine())
                .param("luogo", hackathon.luogo())
                .param("premio", hackathon.premio())
                .param("dimensioneTeamMassima", hackathon.dimensioneTeamMassima())
                .param("organizzatore", hackathon.idOrganizzatore())
                .query(Integer.class)
                .single();
    }

    /**
     * Restituisce l'id dell'Organizzatore di un hackathon.
     *
     * @principale Entity, UC Avanza stato, Aggiungi mentore, Proclama vincitore.
     * @param idHackathon id dell'hackathon
     * @return l'id dell'Organizzatore, oppure vuoto se l'hackathon non esiste
     */
    public Optional<Integer> trovaOrganizzatore(int idHackathon) {
        return jdbc.sql("SELECT organizzatore FROM hackathon WHERE id = :id")
                .param("id", idHackathon)
                .query(Integer.class)
                .optional();
    }

    /**
     * Cambia lo stato di un hackathon, ma solo se è ancora nello stato atteso.
     * <p>
     * La condizione sullo stato di partenza evita che due richieste contemporanee
     * facciano avanzare l'hackathon due volte: la seconda non trova più la riga.
     *
     * @principale Entity, UC Avanza stato.
     * @param idHackathon id dell'hackathon
     * @param da          stato in cui l'hackathon deve trovarsi
     * @param a           nuovo stato
     * @return {@code true} se lo stato è cambiato, {@code false} se l'hackathon non era più nello stato atteso
     */
    public boolean aggiornaStato(int idHackathon, StatoHackathon da, StatoHackathon a) {
        return jdbc.sql("UPDATE hackathon SET stato = :a WHERE id = :id AND stato = :da")
                .param("a", a.name())
                .param("id", idHackathon)
                .param("da", da.name())
                .update() == 1;
    }

    /**
     * Restituisce l'id del Giudice di un hackathon.
     *
     * @principale Entity, UC Valuta sottomissione.
     * @param idHackathon id dell'hackathon
     * @return l'id del Giudice, oppure vuoto se l'hackathon non esiste o non ha un Giudice
     */
    public Optional<Integer> trovaGiudice(int idHackathon) {
        return jdbc.sql("SELECT giudice FROM hackathon WHERE id = :id AND giudice IS NOT NULL")
                .param("id", idHackathon)
                .query(Integer.class)
                .optional();
    }

    /**
     * Verifica se un utente fa parte dello staff di un hackathon: Organizzatore, Giudice o Mentore.
     *
     * @principale Entity, UC Visualizza sottomissioni (staff).
     * @param idUtente    id dell'utente
     * @param idHackathon id dell'hackathon
     * @return {@code true} se l'utente è assegnato all'hackathon come staff
     */
    public boolean eStaff(int idUtente, int idHackathon) {
        return jdbc.sql("""
                        SELECT EXISTS (
                            SELECT 1 FROM hackathon h
                            WHERE h.id = :idHackathon
                              AND (h.organizzatore = :idUtente OR h.giudice = :idUtente
                                   OR EXISTS (SELECT 1 FROM moderatore m
                                              WHERE m.id_hackathon = h.id AND m.id_utente = :idUtente)))
                        """)
                .param("idHackathon", idHackathon)
                .param("idUtente", idUtente)
                .query(Boolean.class)
                .single();
    }

    /**
     * Elenca gli hackathon a cui un utente è assegnato come staff.
     *
     * @principale Entity, UC Visualizza hackathon assegnati.
     * @param idUtente id dell'utente
     * @return gli hackathon ordinati per data di inizio, lista vuota se non ne ha
     */
    public List<HackathonPubblicoRecord> elencaPerStaff(int idUtente) {
        return jdbc.sql("""
                        SELECT %s
                        FROM hackathon h
                        WHERE h.organizzatore = :idUtente OR h.giudice = :idUtente
                           OR EXISTS (SELECT 1 FROM moderatore m WHERE m.id_hackathon = h.id AND m.id_utente = :idUtente)
                        ORDER BY h.data_inizio
                        """.formatted(COLONNE_PUBBLICHE))
                .param("idUtente", idUtente)
                .query(MAPPER_PUBBLICO)
                .list();
    }

    /**
     * Conclude l'hackathon registrando il team vincitore, ma solo se è ancora in valutazione.
     * <p>
     * Il vincolo {@code fk_hackathon_vincitore} garantisce che il vincitore sia un team iscritto.
     *
     * @principale Entity, UC Proclama vincitore.
     * @param idHackathon id dell'hackathon
     * @param idTeam      id del team vincitore
     * @return {@code true} se l'hackathon è stato concluso, {@code false} se non era più in valutazione
     */
    public boolean concludi(int idHackathon, int idTeam) {
        return jdbc.sql("""
                        UPDATE hackathon SET stato = :concluso, id_team_vincitore = :idTeam
                        WHERE id = :id AND stato = :inValutazione
                        """)
                .param("concluso", StatoHackathon.CONCLUSO.name())
                .param("idTeam", idTeam)
                .param("id", idHackathon)
                .param("inValutazione", StatoHackathon.IN_VALUTAZIONE.name())
                .update() == 1;
    }

    /**
     * Elenca tutti gli hackathon presenti nel sistema, dal più vicino al più lontano.
     *
     * @principale Entity, UC Consulta hackathon.
     * @return le informazioni pubbliche di tutti gli hackathon, lista vuota se non ce ne sono
     */
    public List<HackathonPubblicoRecord> elencaTutti() {
        return jdbc.sql("SELECT " + COLONNE_PUBBLICHE + " FROM hackathon h ORDER BY h.data_inizio")
                .query(MAPPER_PUBBLICO)
                .list();
    }

    /**
     * Cerca un hackathon per id.
     *
     * @principale Entity, UC Consulta hackathon, Iscrivi team, Invia sottomissione.
     * @param idHackathon id dell'hackathon
     * @return le informazioni pubbliche, oppure vuoto se l'hackathon non esiste
     */
    public Optional<HackathonPubblicoRecord> trovaPerId(int idHackathon) {
        return jdbc.sql("SELECT " + COLONNE_PUBBLICHE + " FROM hackathon h WHERE h.id = :id")
                .param("id", idHackathon)
                .query(MAPPER_PUBBLICO)
                .optional();
    }

    /**
     * Cerca un hackathon per id e restituisce tutte le sue informazioni, compresi
     * regolamento, Giudice, Mentori e team vincitore.
     *
     * @principale Entity, UC Consulta dettaglio hackathon.
     * @param idHackathon id dell'hackathon
     * @return il dettaglio completo, oppure vuoto se l'hackathon non esiste
     */
    public Optional<HackathonDettaglioRecord> trovaDettaglio(int idHackathon) {
        Optional<HackathonDettaglioRecord> senzaMentori = jdbc.sql("""
                        SELECT %s, h.regolamento,
                               g.nome_pubblico AS nome_giudice,
                               t.nome_del_team AS nome_team_vincitore
                        FROM hackathon h
                        LEFT JOIN utente g ON g.id = h.giudice
                        LEFT JOIN team t ON t.id = h.id_team_vincitore
                        WHERE h.id = :id
                        """.formatted(COLONNE_PUBBLICHE))
                .param("id", idHackathon)
                .query((rs, numeroRiga) -> new HackathonDettaglioRecord(
                        MAPPER_PUBBLICO.mapRow(rs, numeroRiga),
                        rs.getString("regolamento"),
                        rs.getString("nome_giudice"),
                        List.of(),
                        rs.getString("nome_team_vincitore")))
                .optional();

        // I mentori si leggono con una seconda query, a risultato precedente già chiuso.
        return senzaMentori.map(dettaglio -> new HackathonDettaglioRecord(
                dettaglio.informazioniPubbliche(),
                dettaglio.regolamento(),
                dettaglio.giudice(),
                elencaNomiMentori(idHackathon),
                dettaglio.teamVincitore()));
    }

    /**
     * Elenca gli hackathon a cui è iscritto un team.
     *
     * @principale Entity, UC Consulta hackathon iscritti.
     * @param idTeam id del team
     * @return le informazioni pubbliche degli hackathon, lista vuota se il team non è iscritto a nessuno
     */
    public List<HackathonPubblicoRecord> elencaPerTeam(int idTeam) {
        return jdbc.sql("""
                        SELECT %s
                        FROM hackathon h
                        JOIN iscrizione i ON i.id_hackathon = h.id
                        WHERE i.id_team = :idTeam
                        ORDER BY h.data_inizio
                        """.formatted(COLONNE_PUBBLICHE))
                .param("idTeam", idTeam)
                .query(MAPPER_PUBBLICO)
                .list();
    }

    /**
     * Elenca i nomi pubblici dei Mentori assegnati a un hackathon.
     * <p>
     * La tabella {@code moderatore} collega lo staff agli hackathon; dato che il Giudice
     * ha una colonna dedicata, qui si tengono solo gli utenti con classe Mentore.
     *
     * @supporto Lettura di supporto a {@link #trovaDettaglio(int)}.
     * @param idHackathon id dell'hackathon
     * @return i nomi pubblici dei Mentori in ordine alfabetico
     */
    private List<String> elencaNomiMentori(int idHackathon) {
        return jdbc.sql("""
                        SELECT u.nome_pubblico
                        FROM moderatore m
                        JOIN utente u ON u.id = m.id_utente
                        WHERE m.id_hackathon = :idHackathon AND u.class = :classeMentore
                        ORDER BY u.nome_pubblico
                        """)
                .param("idHackathon", idHackathon)
                .param("classeMentore", ClasseUtente.MENTORE.codice())
                .query(String.class)
                .list();
    }
}
