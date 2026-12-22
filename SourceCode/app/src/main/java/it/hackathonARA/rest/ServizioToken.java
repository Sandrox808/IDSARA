package it.hackathonARA.rest;

import it.hackathonARA.condiviso.eccezioni.CredenzialiNonValideException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Emette e verifica i token JWT usati dalla CLI per autenticarsi.
 * <p>
 * Il token è un JWT firmato con HMAC-SHA256 (algoritmo {@code HS256}), scritto a mano con
 * {@link Mac}, senza librerie esterne: è formato da intestazione, contenuto e firma,
 * codificati in Base64URL e separati da un punto. Il contenuto ha solo tre campi:
 * <ul>
 *   <li>{@code sub}: l'id dell'utente;</li>
 *   <li>{@code iat}: quando è stato emesso, in secondi;</li>
 *   <li>{@code exp}: quando scade, in secondi.</li>
 * </ul>
 * Il ruolo non è nel token perché cambia nel tempo: i Control lo rileggono dal database
 * a ogni operazione.
 *
 * @bce Boundary
 */
@Component
public class ServizioToken {

    /** Algoritmo della firma, nel nome usato da {@link Mac}. */
    private static final String ALGORITMO = "HmacSHA256";

    /** Lunghezza minima del segreto: HS256 richiede una chiave di almeno 256 bit. */
    private static final int LUNGHEZZA_MINIMA_SEGRETO = 32;

    /** Messaggio unico per ogni token rifiutato: non si rivela al client il motivo preciso. */
    private static final String TOKEN_NON_VALIDO = "Token non valido o scaduto: esegui di nuovo l'accesso.";

    private static final Base64.Encoder CODIFICA = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODIFICA = Base64.getUrlDecoder();

    /** Intestazione fissa: un token con un'intestazione diversa (per esempio {@code alg: none}) è rifiutato. */
    private static final String INTESTAZIONE = codifica("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");

    private final SecretKeySpec chiave;
    private final Duration durata;
    private final Clock clock;
    private final JsonMapper json = JsonMapper.builder().build();

    /**
     * Crea il servizio leggendo segreto e durata da {@code application.properties}.
     *
     * @supporto Costruttore.
     * @param segreto segreto per la firma, almeno 32 caratteri
     * @param durata  durata di validità di un token
     * @param clock   orologio, sostituibile nei test
     * @throws IllegalStateException se il segreto è troppo corto
     */
    public ServizioToken(@Value("${hackhub.jwt.segreto}") String segreto,
                         @Value("${hackhub.jwt.durata:PT8H}") Duration durata,
                         Clock clock) {
        byte[] byteSegreto = segreto.getBytes(StandardCharsets.UTF_8);
        if (byteSegreto.length < LUNGHEZZA_MINIMA_SEGRETO) {
            throw new IllegalStateException(
                    "hackhub.jwt.segreto deve avere almeno " + LUNGHEZZA_MINIMA_SEGRETO + " caratteri.");
        }
        this.chiave = new SecretKeySpec(byteSegreto, ALGORITMO);
        this.durata = durata;
        this.clock = clock;
    }

    /**
     * Emette un token per l'utente che ha appena eseguito l'accesso.
     *
     * @principale UC Accesso (REST).
     * @param idUtente id dell'utente autenticato
     * @return il token JWT firmato
     */
    public String emetti(int idUtente) {
        long adesso = clock.instant().getEpochSecond();
        Map<String, Object> contenuto = new LinkedHashMap<>();
        contenuto.put("sub", String.valueOf(idUtente));
        contenuto.put("iat", adesso);
        contenuto.put("exp", adesso + durata.toSeconds());
        String corpo = INTESTAZIONE + "." + codifica(json.writeValueAsString(contenuto));
        return corpo + "." + CODIFICA.encodeToString(firma(corpo));
    }

    /**
     * Verifica firma e scadenza di un token e ne estrae l'id dell'utente.
     *
     * @principale Autenticazione di ogni richiesta REST.
     * @param token token ricevuto nell'intestazione {@code Authorization}
     * @return l'id dell'utente a cui è stato emesso
     * @throws CredenzialiNonValideException se il token è malformato, alterato o scaduto
     */
    public int verifica(String token) {
        try {
            String[] parti = token.split("\\.", -1);
            if (parti.length != 3 || !parti[0].equals(INTESTAZIONE)) {
                throw new CredenzialiNonValideException(TOKEN_NON_VALIDO);
            }
            byte[] firmaAttesa = firma(parti[0] + "." + parti[1]);
            // Confronto a tempo costante: non rivela quanti byte della firma sono corretti.
            if (!MessageDigest.isEqual(firmaAttesa, DECODIFICA.decode(parti[2]))) {
                throw new CredenzialiNonValideException(TOKEN_NON_VALIDO);
            }
            Map<String, Object> contenuto = json.readValue(DECODIFICA.decode(parti[1]), new TypeReference<>() { });
            long scadenza = ((Number) contenuto.get("exp")).longValue();
            if (clock.instant().getEpochSecond() >= scadenza) {
                throw new CredenzialiNonValideException(TOKEN_NON_VALIDO);
            }
            return Integer.parseInt((String) contenuto.get("sub"));
        } catch (CredenzialiNonValideException e) {
            throw e;
        } catch (RuntimeException e) {
            // Base64 non valido, JSON non valido, campi mancanti o di tipo sbagliato.
            throw new CredenzialiNonValideException(TOKEN_NON_VALIDO);
        }
    }

    /**
     * Calcola la firma HMAC-SHA256 di intestazione e contenuto.
     *
     * @supporto Firma del token.
     * @param corpo intestazione e contenuto codificati, separati da un punto
     * @return i byte della firma
     */
    private byte[] firma(String corpo) {
        try {
            Mac mac = Mac.getInstance(ALGORITMO);
            mac.init(chiave);
            return mac.doFinal(corpo.getBytes(StandardCharsets.US_ASCII));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HmacSHA256 non disponibile", e);
        }
    }

    /**
     * Codifica un testo in Base64URL senza padding, come richiede lo standard JWT.
     *
     * @supporto Codifica.
     * @param testo testo da codificare
     * @return il testo codificato
     */
    private static String codifica(String testo) {
        return CODIFICA.encodeToString(testo.getBytes(StandardCharsets.UTF_8));
    }
}
