package it.hackathonARA.condiviso;

import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Controlli di formato sui dati inseriti dall'utente.
 * <p>
 * La usano le classi Boundary prima di passare i dati ai Control. I Control ricevono
 * quindi valori già puliti: testi senza spazi iniziali e finali, mail in minuscolo.
 * Contiene solo metodi statici e non si può istanziare.
 */
public final class ValidazioneInput {

    /** Lunghezza minima della password scelta in registrazione. */
    public static final int LUNGHEZZA_MINIMA_PASSWORD = 8;

    /** Lunghezza massima delle colonne {@code varchar(100)}: nome, nome pubblico, nome del team. */
    public static final int LUNGHEZZA_NOME = 100;

    /** Lunghezza massima delle colonne {@code varchar(255)}: mail e password. */
    public static final int LUNGHEZZA_MAIL_PASSWORD = 255;

    /** Lunghezza massima del contenuto di una sottomissione. */
    public static final int LUNGHEZZA_SOTTOMISSIONE = 10_000;

    /** Lunghezza massima delle colonne {@code varchar(150)} di {@code hackathon}: nome, luogo, premio. */
    public static final int LUNGHEZZA_CAMPO_HACKATHON = 150;

    /** Lunghezza massima del regolamento di un hackathon. */
    public static final int LUNGHEZZA_REGOLAMENTO = 20_000;

    /** Lunghezza massima del giudizio scritto del Giudice: la traccia chiede un "breve giudizio". */
    public static final int LUNGHEZZA_GIUDIZIO = 2_000;

    /** Lunghezza massima della descrizione di una richiesta di supporto o di una segnalazione. */
    public static final int LUNGHEZZA_DESCRIZIONE = 2_000;

    /** Voto minimo che il Giudice può assegnare. */
    public static final int VOTO_MINIMO = 0;

    /** Voto massimo che il Giudice può assegnare. */
    public static final int VOTO_MASSIMO = 10;

    /** Formato minimo di una mail: testo, chiocciola, dominio con almeno un punto. */
    private static final Pattern FORMATO_MAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    /**
     * Classe di sole funzioni statiche: non va istanziata.
     *
     * @supporto Costruttore privato.
     */
    private ValidazioneInput() {
    }

    /**
     * Controlla che un testo obbligatorio non sia vuoto e non superi la lunghezza massima.
     *
     * @supporto Controllo di formato.
     * @param valore           testo inserito dall'utente
     * @param nomeCampo        nome del campo, usato nel messaggio di errore
     * @param lunghezzaMassima numero massimo di caratteri ammessi
     * @return il testo senza spazi iniziali e finali
     * @throws DatiNonValidiException se il testo è nullo, vuoto o troppo lungo
     */
    public static String richiediTesto(String valore, String nomeCampo, int lunghezzaMassima) {
        if (valore == null || valore.isBlank()) {
            throw new DatiNonValidiException("Il campo '" + nomeCampo + "' è obbligatorio.");
        }
        String pulito = valore.strip();
        if (pulito.length() > lunghezzaMassima) {
            throw new DatiNonValidiException(
                    "Il campo '" + nomeCampo + "' supera i " + lunghezzaMassima + " caratteri.");
        }
        return pulito;
    }

    /**
     * Controlla il formato di una mail e la normalizza in minuscolo, così che
     * "Mario@Mail.it" e "mario@mail.it" corrispondano allo stesso account.
     *
     * @supporto Controllo di formato.
     * @param mail mail inserita dall'utente
     * @return la mail senza spazi e in minuscolo
     * @throws DatiNonValidiException se la mail è vuota, troppo lunga o non ha un formato valido
     */
    public static String richiediMail(String mail) {
        String pulita = richiediTesto(mail, "mail", LUNGHEZZA_MAIL_PASSWORD).toLowerCase(Locale.ROOT);
        if (!FORMATO_MAIL.matcher(pulita).matches()) {
            throw new DatiNonValidiException("La mail '" + pulita + "' non ha un formato valido.");
        }
        return pulita;
    }

    /**
     * Controlla la password scelta in registrazione. Gli spazi non vengono rimossi:
     * fanno parte della password.
     *
     * @supporto Controllo di formato.
     * @param password password scelta dall'utente
     * @return la password invariata
     * @throws DatiNonValidiException se la password è vuota, troppo corta o troppo lunga
     */
    public static String richiediNuovaPassword(String password) {
        richiediPassword(password);
        if (password.length() < LUNGHEZZA_MINIMA_PASSWORD) {
            throw new DatiNonValidiException(
                    "La password deve avere almeno " + LUNGHEZZA_MINIMA_PASSWORD + " caratteri.");
        }
        if (password.length() > LUNGHEZZA_MAIL_PASSWORD) {
            throw new DatiNonValidiException(
                    "La password supera i " + LUNGHEZZA_MAIL_PASSWORD + " caratteri.");
        }
        return password;
    }

    /**
     * Controlla che la password inserita all'accesso non sia vuota.
     *
     * @supporto Controllo di formato.
     * @param password password inserita dall'utente
     * @return la password invariata
     * @throws DatiNonValidiException se la password è nulla o vuota
     */
    public static String richiediPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new DatiNonValidiException("Il campo 'password' è obbligatorio.");
        }
        return password;
    }

    /**
     * Controlla che il voto del Giudice sia compreso tra 0 e 10.
     *
     * @supporto Controllo di formato.
     * @param voto voto inserito
     * @return il voto invariato
     * @throws DatiNonValidiException se il voto è fuori dall'intervallo
     */
    public static int richiediVoto(int voto) {
        if (voto < VOTO_MINIMO || voto > VOTO_MASSIMO) {
            throw new DatiNonValidiException(
                    "Il voto deve essere compreso tra " + VOTO_MINIMO + " e " + VOTO_MASSIMO + ".");
        }
        return voto;
    }

    /**
     * Controlla che una data e ora sia presente.
     *
     * @supporto Controllo di formato.
     * @param valore    data e ora inserita
     * @param nomeCampo nome del campo, per il messaggio di errore
     * @return la data invariata
     * @throws DatiNonValidiException se la data manca
     */
    public static OffsetDateTime richiediDataOra(OffsetDateTime valore, String nomeCampo) {
        if (valore == null) {
            throw new DatiNonValidiException("Il campo '" + nomeCampo + "' è obbligatorio.");
        }
        return valore;
    }

    /**
     * Controlla che un identificativo sia positivo: gli id generati dal database partono da 1.
     *
     * @supporto Controllo di formato.
     * @param id        identificativo ricevuto
     * @param nomeCampo nome del campo, usato nel messaggio di errore
     * @return l'identificativo invariato
     * @throws DatiNonValidiException se l'identificativo è zero o negativo
     */
    public static int richiediId(int id, String nomeCampo) {
        if (id <= 0) {
            throw new DatiNonValidiException("Il campo '" + nomeCampo + "' deve essere un numero positivo.");
        }
        return id;
    }

    /**
     * Controlla che un numero obbligatorio sia presente. Serve ai corpi JSON delle API REST,
     * dove un campo numerico mancante arriva come {@code null} e non deve diventare 0 in silenzio.
     *
     * @supporto Controllo di formato.
     * @param valore    numero ricevuto
     * @param nomeCampo nome del campo, usato nel messaggio di errore
     * @return il numero come {@code int}
     * @throws DatiNonValidiException se il numero manca
     */
    public static int richiediNumero(Integer valore, String nomeCampo) {
        if (valore == null) {
            throw new DatiNonValidiException("Il campo '" + nomeCampo + "' è obbligatorio.");
        }
        return valore;
    }
}
