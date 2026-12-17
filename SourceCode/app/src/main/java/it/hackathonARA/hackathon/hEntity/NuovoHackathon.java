package it.hackathonARA.hackathon.hEntity;

import it.hackathonARA.condiviso.ValidazioneInput;
import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Hackathon pronto per essere salvato: è il <b>prodotto</b> del pattern <b>Builder</b>.
 * <p>
 * Contiene tutte le informazioni essenziali richieste dalla traccia: nome, regolamento,
 * scadenza iscrizioni, date di inizio e fine, luogo, premio in denaro, dimensione massima
 * del team, un Giudice e uno o più Mentori.
 * <p>
 * Si ottiene solo con {@link #builder()}: il costruttore è privato, quindi non esiste
 * un {@code NuovoHackathon} che non sia passato dai controlli di {@link Builder#build()}.
 * Per questo è una classe e non un {@code record}: il costruttore di un record è
 * sempre pubblico e permetterebbe di aggirare il Builder.
 * <p>
 * L'oggetto è immutabile: tutti i campi sono {@code final}, la lista dei Mentori è una
 * copia non modificabile e non ci sono metodi di modifica. I campi facoltativi
 * ({@code regolamento}, {@code luogo}) valgono {@code null} quando non sono stati indicati.
 * <p>
 * Esempio:
 * <pre>{@code
 * NuovoHackathon hackathon = NuovoHackathon.builder()
 *         .organizzatore(100000)
 *         .nome("HackHub 2027")
 *         .fineIscrizioni(fineIscrizioni)
 *         .periodo(inizio, fine)
 *         .dimensioneTeamMassima(4)
 *         .premio(new BigDecimal("1000.00"))
 *         .giudice(100001)
 *         .mentore(100002)
 *         .mentore(100003)
 *         .luogo("Camerino")
 *         .build();
 * }</pre>
 *
 * @bce Entity
 */
public final class NuovoHackathon {

    /** Premio massimo ammesso dalla colonna {@code numeric(10,2)}: 8 cifre intere. */
    private static final BigDecimal PREMIO_MASSIMO = new BigDecimal("99999999.99");

    private final int idOrganizzatore;
    private final String nome;
    private final String regolamento;
    private final OffsetDateTime dataFineIscrizione;
    private final OffsetDateTime dataInizio;
    private final OffsetDateTime dataFine;
    private final String luogo;
    private final BigDecimal premio;
    private final int dimensioneTeamMassima;
    private final int idGiudice;
    private final List<Integer> idMentori;

    /**
     * Copia i valori dal Builder, che li ha già controllati.
     *
     * @supporto Costruttore privato, chiamato solo da {@link Builder#build()}.
     * @param builder builder con i valori validi
     */
    private NuovoHackathon(Builder builder) {
        this.idOrganizzatore = builder.idOrganizzatore;
        this.nome = builder.nome;
        this.regolamento = builder.regolamento;
        this.dataFineIscrizione = builder.dataFineIscrizione;
        this.dataInizio = builder.dataInizio;
        this.dataFine = builder.dataFine;
        this.luogo = builder.luogo;
        this.premio = builder.premio;
        this.dimensioneTeamMassima = builder.dimensioneTeamMassima;
        this.idGiudice = builder.idGiudice;
        this.idMentori = List.copyOf(builder.idMentori);
    }

    /**
     * Crea un Builder vuoto. Ogni creazione di un hackathon deve usarne uno nuovo:
     * il Builder conserva i valori inseriti e non va condiviso.
     *
     * @principale Pattern Builder: punto di partenza della costruzione, UC Crea hackathon.
     * @return un nuovo Builder senza valori
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Restituisce le informazioni pubbliche dell'hackathon appena salvato, nello stato iniziale.
     *
     * @supporto Conversione dopo l'inserimento nel database.
     * @param id id generato dal database
     * @return le informazioni pubbliche, con stato {@link StatoHackathon#IN_ISCRIZIONE}
     */
    public HackathonPubblicoRecord comeRecordPubblico(int id) {
        return new HackathonPubblicoRecord(id, nome, StatoHackathon.IN_ISCRIZIONE, dataInizio,
                dataFineIscrizione, dataFine, luogo, premio, dimensioneTeamMassima);
    }

    /**
     * Restituisce il valore del campo omonimo.
     *
     * @supporto Accesso in lettura.
     * @return id dell'Organizzatore che crea l'hackathon
     */
    public int idOrganizzatore() {
        return idOrganizzatore;
    }

    /**
     * Restituisce il valore del campo omonimo.
     *
     * @supporto Accesso in lettura.
     * @return nome dell'hackathon
     */
    public String nome() {
        return nome;
    }

    /**
     * Restituisce il valore del campo omonimo.
     *
     * @supporto Accesso in lettura.
     * @return regolamento, oppure {@code null} se non indicato
     */
    public String regolamento() {
        return regolamento;
    }

    /**
     * Restituisce il valore del campo omonimo.
     *
     * @supporto Accesso in lettura.
     * @return scadenza delle iscrizioni dei team
     */
    public OffsetDateTime dataFineIscrizione() {
        return dataFineIscrizione;
    }

    /**
     * Restituisce il valore del campo omonimo.
     *
     * @supporto Accesso in lettura.
     * @return data e ora di inizio
     */
    public OffsetDateTime dataInizio() {
        return dataInizio;
    }

    /**
     * Restituisce il valore del campo omonimo.
     *
     * @supporto Accesso in lettura.
     * @return data e ora di fine, che è anche la scadenza delle sottomissioni
     */
    public OffsetDateTime dataFine() {
        return dataFine;
    }

    /**
     * Restituisce il valore del campo omonimo.
     *
     * @supporto Accesso in lettura.
     * @return luogo di svolgimento, oppure {@code null} se non indicato
     */
    public String luogo() {
        return luogo;
    }

    /**
     * Restituisce il valore del campo omonimo.
     *
     * @supporto Accesso in lettura.
     * @return premio in denaro in euro, con al massimo due decimali
     */
    public BigDecimal premio() {
        return premio;
    }

    /**
     * Restituisce il valore del campo omonimo.
     *
     * @supporto Accesso in lettura.
     * @return numero massimo di membri per team
     */
    public int dimensioneTeamMassima() {
        return dimensioneTeamMassima;
    }

    /**
     * Restituisce il valore del campo omonimo.
     *
     * @supporto Accesso in lettura.
     * @return id dell'utente scelto come Giudice
     */
    public int idGiudice() {
        return idGiudice;
    }

    /**
     * Restituisce il valore del campo omonimo.
     *
     * @supporto Accesso in lettura.
     * @return id degli utenti scelti come Mentori, almeno uno, in una lista non modificabile
     */
    public List<Integer> idMentori() {
        return idMentori;
    }

    /**
     * <b>Builder</b> di {@link NuovoHackathon}: raccoglie i valori un passo alla volta
     * e li controlla tutti insieme in {@link #build()}.
     * <p>
     * I metodi restituiscono il Builder stesso, così le chiamate si possono concatenare.
     * Non è un bean di Spring: ha uno stato e deve essere creato nuovo a ogni uso
     * con {@link NuovoHackathon#builder()}.
     * <p>
     * Campi obbligatori: organizzatore, nome, fine iscrizioni, periodo (inizio e fine),
     * dimensione massima del team, premio, Giudice e almeno un Mentore.
     * Campi facoltativi: regolamento, luogo.
     *
     * @bce Entity
     */
    public static final class Builder {

        private int idOrganizzatore;
        private String nome;
        private String regolamento;
        private OffsetDateTime dataFineIscrizione;
        private OffsetDateTime dataInizio;
        private OffsetDateTime dataFine;
        private String luogo;
        private BigDecimal premio;
        private int dimensioneTeamMassima;
        private int idGiudice;
        /** Insieme ordinato: mantiene l'ordine di inserimento e ignora i doppioni. */
        private final Set<Integer> idMentori = new LinkedHashSet<>();

        /**
         * Crea un Builder vuoto.
         *
         * @supporto Costruttore privato: si usa {@link NuovoHackathon#builder()}.
         */
        private Builder() {
        }

        /**
         * Imposta l'Organizzatore che crea l'hackathon. Obbligatorio.
         *
         * @principale Pattern Builder: passo di costruzione, UC Crea hackathon.
         * @param idOrganizzatore id dell'Organizzatore autenticato
         * @return questo Builder
         */
        public Builder organizzatore(int idOrganizzatore) {
            this.idOrganizzatore = idOrganizzatore;
            return this;
        }

        /**
         * Imposta il nome dell'hackathon. Obbligatorio.
         *
         * @principale Pattern Builder: passo di costruzione, UC Crea hackathon.
         * @param nome nome dell'hackathon, massimo 150 caratteri
         * @return questo Builder
         */
        public Builder nome(String nome) {
            this.nome = nome;
            return this;
        }

        /**
         * Imposta il regolamento. Facoltativo.
         *
         * @principale Pattern Builder: passo di costruzione, UC Crea hackathon.
         * @param regolamento testo del regolamento
         * @return questo Builder
         */
        public Builder regolamento(String regolamento) {
            this.regolamento = regolamento;
            return this;
        }

        /**
         * Imposta la scadenza delle iscrizioni dei team. Obbligatoria.
         *
         * @principale Pattern Builder: passo di costruzione, UC Crea hackathon.
         * @param dataFineIscrizione data e ora oltre le quali i team non possono più iscriversi
         * @return questo Builder
         */
        public Builder fineIscrizioni(OffsetDateTime dataFineIscrizione) {
            this.dataFineIscrizione = dataFineIscrizione;
            return this;
        }

        /**
         * Imposta il periodo di svolgimento. Obbligatorio.
         *
         * @principale Pattern Builder: passo di costruzione, UC Crea hackathon.
         * @param dataInizio data e ora di inizio
         * @param dataFine   data e ora di fine, che è anche la scadenza delle sottomissioni
         * @return questo Builder
         */
        public Builder periodo(OffsetDateTime dataInizio, OffsetDateTime dataFine) {
            this.dataInizio = dataInizio;
            this.dataFine = dataFine;
            return this;
        }

        /**
         * Imposta il numero massimo di membri per team. Obbligatorio.
         *
         * @principale Pattern Builder: passo di costruzione, UC Crea hackathon.
         * @param dimensioneTeamMassima numero massimo di membri, almeno 1
         * @return questo Builder
         */
        public Builder dimensioneTeamMassima(int dimensioneTeamMassima) {
            this.dimensioneTeamMassima = dimensioneTeamMassima;
            return this;
        }

        /**
         * Imposta il luogo di svolgimento. Facoltativo.
         *
         * @principale Pattern Builder: passo di costruzione, UC Crea hackathon.
         * @param luogo luogo, massimo 150 caratteri
         * @return questo Builder
         */
        public Builder luogo(String luogo) {
            this.luogo = luogo;
            return this;
        }

        /**
         * Imposta il premio in denaro che il Sistema di Pagamento erogherà al team vincitore. Obbligatorio.
         *
         * @principale Pattern Builder: passo di costruzione, UC Crea hackathon.
         * @param premio importo in euro, maggiore di zero e con al massimo due decimali
         * @return questo Builder
         */
        public Builder premio(BigDecimal premio) {
            this.premio = premio;
            return this;
        }

        /**
         * Imposta il Giudice dell'hackathon. Obbligatorio.
         *
         * @principale Pattern Builder: passo di costruzione, UC Crea hackathon.
         * @param idGiudice id dell'utente scelto come Giudice
         * @return questo Builder
         */
        public Builder giudice(int idGiudice) {
            this.idGiudice = idGiudice;
            return this;
        }

        /**
         * Aggiunge un Mentore. Si può chiamare più volte; serve almeno un Mentore.
         * Lo stesso utente aggiunto due volte conta una volta sola.
         *
         * @principale Pattern Builder: passo di costruzione, UC Crea hackathon.
         * @param idMentore id dell'utente scelto come Mentore
         * @return questo Builder
         */
        public Builder mentore(int idMentore) {
            this.idMentori.add(idMentore);
            return this;
        }

        /**
         * Aggiunge più Mentori in una volta. Equivale a chiamare {@link #mentore(int)} per ciascuno.
         *
         * @principale Pattern Builder: passo di costruzione, UC Crea hackathon.
         * @param idMentori id degli utenti scelti come Mentori
         * @return questo Builder
         */
        public Builder mentori(Collection<Integer> idMentori) {
            if (idMentori != null) {
                idMentori.forEach(this::mentore);
            }
            return this;
        }

        /**
         * Controlla tutti i valori e, se sono validi, crea l'hackathon.
         * <p>
         * I controlli non si fermano al primo errore: il messaggio li elenca tutti,
         * così l'Organizzatore può correggere ogni campo in una volta sola.
         * Regole controllate:
         * <ul>
         *   <li>organizzatore indicato;</li>
         *   <li>nome presente e non più lungo di 150 caratteri;</li>
         *   <li>fine iscrizioni, inizio e fine presenti;</li>
         *   <li>fine iscrizioni non successiva all'inizio, inizio precedente alla fine;</li>
         *   <li>dimensione massima del team almeno 1;</li>
         *   <li>premio presente, maggiore di zero, al massimo due decimali;</li>
         *   <li>un Giudice e almeno un Mentore, tutti diversi tra loro e dall'Organizzatore;</li>
         *   <li>campi facoltativi entro la lunghezza massima; se vuoti diventano {@code null}.</li>
         * </ul>
         * Le regole che dipendono dal database (gli utenti esistono e sono liberi) o dal
         * momento attuale (iscrizioni già scadute) non sono qui: le controlla il director.
         *
         * @principale Pattern Builder: costruzione del prodotto, UC Crea hackathon.
         * @return l'hackathon costruito, immutabile
         * @throws DatiNonValidiException se uno o più valori non sono validi
         */
        public NuovoHackathon build() {
            List<String> errori = new ArrayList<>();

            if (idOrganizzatore <= 0) {
                errori.add("organizzatore mancante");
            }
            nome = testoObbligatorio(nome, "nome", ValidazioneInput.LUNGHEZZA_CAMPO_HACKATHON, errori);
            regolamento = testoFacoltativo(regolamento, "regolamento", ValidazioneInput.LUNGHEZZA_REGOLAMENTO, errori);
            luogo = testoFacoltativo(luogo, "luogo", ValidazioneInput.LUNGHEZZA_CAMPO_HACKATHON, errori);
            controllaDate(errori);
            if (dimensioneTeamMassima < 1) {
                errori.add("la dimensione massima del team deve essere almeno 1");
            }
            controllaPremio(errori);
            controllaStaff(errori);

            if (!errori.isEmpty()) {
                throw new DatiNonValidiException("Dati dell'hackathon non validi: " + String.join("; ", errori) + ".");
            }
            return new NuovoHackathon(this);
        }

        /**
         * Controlla che le tre date siano presenti e nell'ordine giusto:
         * fine iscrizioni ≤ inizio &lt; fine.
         *
         * @supporto Controllo interno di {@link #build()}.
         * @param errori lista a cui aggiungere gli errori trovati
         */
        private void controllaDate(List<String> errori) {
            if (dataFineIscrizione == null) {
                errori.add("la data di fine iscrizioni è obbligatoria");
            }
            if (dataInizio == null || dataFine == null) {
                errori.add("le date di inizio e di fine sono obbligatorie");
                return;
            }
            if (!dataInizio.isBefore(dataFine)) {
                errori.add("la data di inizio deve precedere la data di fine");
            }
            if (dataFineIscrizione != null && dataFineIscrizione.isAfter(dataInizio)) {
                errori.add("le iscrizioni devono chiudersi entro l'inizio dell'hackathon");
            }
        }

        /**
         * Controlla che il premio sia un importo valido in euro.
         *
         * @supporto Controllo interno di {@link #build()}.
         * @param errori lista a cui aggiungere gli errori trovati
         */
        private void controllaPremio(List<String> errori) {
            if (premio == null) {
                errori.add("il premio in denaro è obbligatorio");
                return;
            }
            if (premio.signum() <= 0) {
                errori.add("il premio deve essere maggiore di zero");
            }
            if (premio.stripTrailingZeros().scale() > 2) {
                errori.add("il premio può avere al massimo due decimali");
            }
            if (premio.compareTo(PREMIO_MASSIMO) > 0) {
                errori.add("il premio non può superare " + PREMIO_MASSIMO + " euro");
            }
        }

        /**
         * Controlla lo staff: un Giudice, almeno un Mentore, nessuna persona con due ruoli.
         *
         * @supporto Controllo interno di {@link #build()}.
         * @param errori lista a cui aggiungere gli errori trovati
         */
        private void controllaStaff(List<String> errori) {
            if (idGiudice <= 0) {
                errori.add("il Giudice è obbligatorio");
            }
            if (idMentori.isEmpty()) {
                errori.add("serve almeno un Mentore");
            }
            if (idMentori.stream().anyMatch(id -> id <= 0)) {
                errori.add("l'id di un Mentore non è valido");
            }
            if (idGiudice > 0 && idMentori.contains(idGiudice)) {
                errori.add("il Giudice non può essere anche Mentore");
            }
            if (idOrganizzatore > 0 && (idGiudice == idOrganizzatore || idMentori.contains(idOrganizzatore))) {
                errori.add("l'Organizzatore non può essere anche Giudice o Mentore");
            }
        }

        /**
         * Pulisce un testo obbligatorio e ne controlla la lunghezza.
         *
         * @supporto Controllo interno di {@link #build()}.
         * @param valore           testo inserito
         * @param nomeCampo        nome del campo, usato nel messaggio
         * @param lunghezzaMassima numero massimo di caratteri
         * @param errori           lista a cui aggiungere l'errore trovato
         * @return il testo senza spazi iniziali e finali, oppure {@code null} se mancante
         */
        private static String testoObbligatorio(String valore, String nomeCampo, int lunghezzaMassima,
                                                List<String> errori) {
            String pulito = testoFacoltativo(valore, nomeCampo, lunghezzaMassima, errori);
            if (pulito == null) {
                errori.add("il campo '" + nomeCampo + "' è obbligatorio");
            }
            return pulito;
        }

        /**
         * Pulisce un testo facoltativo e ne controlla la lunghezza. Un testo vuoto
         * o fatto solo di spazi diventa {@code null}, cioè "non indicato".
         *
         * @supporto Controllo interno di {@link #build()}.
         * @param valore           testo inserito
         * @param nomeCampo        nome del campo, usato nel messaggio
         * @param lunghezzaMassima numero massimo di caratteri
         * @param errori           lista a cui aggiungere l'errore trovato
         * @return il testo senza spazi iniziali e finali, oppure {@code null} se vuoto
         */
        private static String testoFacoltativo(String valore, String nomeCampo, int lunghezzaMassima,
                                               List<String> errori) {
            if (valore == null || valore.isBlank()) {
                return null;
            }
            String pulito = valore.strip();
            if (pulito.length() > lunghezzaMassima) {
                errori.add("il campo '" + nomeCampo + "' supera i " + lunghezzaMassima + " caratteri");
            }
            return pulito;
        }
    }
}
