package it.hackathonARA.rest;

import it.hackathonARA.condiviso.eccezioni.CredenzialiNonValideException;
import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;
import it.hackathonARA.condiviso.eccezioni.HackHubException;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Trasforma le eccezioni in risposte HTTP con un corpo {@link RispostaErrore}.
 * <p>
 * Le eccezioni di dominio hanno già un messaggio per l'utente; qui si sceglie solo il codice:
 * <table>
 *   <caption>Eccezione e codice HTTP</caption>
 *   <tr><th>Eccezione</th><th>Codice</th></tr>
 *   <tr><td>{@link DatiNonValidiException}</td><td>400</td></tr>
 *   <tr><td>{@link CredenzialiNonValideException}</td><td>401</td></tr>
 *   <tr><td>{@link OperazioneNonConsentitaException}</td><td>403</td></tr>
 *   <tr><td>{@link RisorsaNonTrovataException}</td><td>404</td></tr>
 * </table>
 * Gli errori imprevisti diventano 500 con un messaggio generico: il dettaglio finisce
 * solo nel log del server, non al client.
 *
 * @bce Boundary
 */
@RestControllerAdvice
public class GestoreErrori {

    private static final Logger LOG = LoggerFactory.getLogger(GestoreErrori.class);

    /**
     * Crea il gestore. Viene istanziato da Spring.
     *
     * @supporto Costruttore.
     */
    public GestoreErrori() {
    }

    /**
     * Gestisce le eccezioni di dominio lanciate da Boundary e Control.
     *
     * @supporto Traduzione delle eccezioni.
     * @param e eccezione di dominio
     * @return la risposta con il codice corrispondente e il messaggio dell'eccezione
     */
    @ExceptionHandler(HackHubException.class)
    public ResponseEntity<RispostaErrore> eccezioneDiDominio(HackHubException e) {
        return risposta(codice(e), e.getMessage());
    }

    /**
     * Gestisce un corpo JSON mancante o malformato, per esempio una data scritta male.
     *
     * @supporto Traduzione delle eccezioni.
     * @param e eccezione di lettura del corpo
     * @return una risposta 400
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RispostaErrore> corpoNonLeggibile(HttpMessageNotReadableException e) {
        return risposta(HttpStatus.BAD_REQUEST,
                "Il corpo della richiesta manca o non è un JSON valido (le date vanno in formato ISO-8601).");
    }

    /**
     * Gestisce un parametro dell'indirizzo del tipo sbagliato, per esempio {@code /hackathon/abc}.
     *
     * @supporto Traduzione delle eccezioni.
     * @param e eccezione di conversione del parametro
     * @return una risposta 400
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<RispostaErrore> parametroNonValido(MethodArgumentTypeMismatchException e) {
        return risposta(HttpStatus.BAD_REQUEST, "Il parametro '" + e.getName() + "' non è valido.");
    }

    /**
     * Gestisce tutte le altre eccezioni. Quelle di Spring MVC che hanno già un codice
     * (indirizzo inesistente, metodo HTTP non supportato, ...) lo mantengono; le altre sono errori interni.
     *
     * @supporto Traduzione delle eccezioni.
     * @param e eccezione imprevista
     * @return la risposta con il codice di Spring oppure 500
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<RispostaErrore> altraEccezione(Exception e) {
        if (e instanceof ErrorResponse rispostaSpring) {
            HttpStatusCode codice = rispostaSpring.getStatusCode();
            String messaggio = codice.value() == HttpStatus.NOT_FOUND.value()
                    ? "Indirizzo inesistente."
                    : "Richiesta non valida (" + codice.value() + ").";
            return risposta(codice, messaggio);
        }
        LOG.error("Errore interno durante una richiesta REST", e);
        return risposta(HttpStatus.INTERNAL_SERVER_ERROR, "Errore interno del server.");
    }

    /**
     * Sceglie il codice HTTP di un'eccezione di dominio.
     *
     * @supporto Traduzione delle eccezioni.
     * @param e eccezione di dominio
     * @return il codice HTTP corrispondente
     */
    static HttpStatus codice(HackHubException e) {
        return switch (e) {
            case DatiNonValidiException ignorata -> HttpStatus.BAD_REQUEST;
            case CredenzialiNonValideException ignorata -> HttpStatus.UNAUTHORIZED;
            case OperazioneNonConsentitaException ignorata -> HttpStatus.FORBIDDEN;
            case RisorsaNonTrovataException ignorata -> HttpStatus.NOT_FOUND;
            default -> HttpStatus.BAD_REQUEST;
        };
    }

    /**
     * Costruisce la risposta di errore.
     *
     * @supporto Costruzione della risposta.
     * @param codice    codice HTTP
     * @param messaggio messaggio per l'utente
     * @return la risposta con corpo {@link RispostaErrore}
     */
    private static ResponseEntity<RispostaErrore> risposta(HttpStatusCode codice, String messaggio) {
        return ResponseEntity.status(codice).body(new RispostaErrore(codice.value(), messaggio));
    }
}
