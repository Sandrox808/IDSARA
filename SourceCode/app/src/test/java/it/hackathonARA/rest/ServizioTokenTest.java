package it.hackathonARA.rest;

import it.hackathonARA.condiviso.eccezioni.CredenzialiNonValideException;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Test dei token JWT: emissione, verifica, alterazione e scadenza.
 */
class ServizioTokenTest {

    private static final String SEGRETO = "segreto-dei-test-lungo-almeno-trentadue-caratteri";
    private static final Instant ADESSO = Instant.parse("2026-12-14T12:00:00Z");
    private static final Duration DURATA = Duration.ofHours(8);

    private final ServizioToken servizio = new ServizioToken(SEGRETO, DURATA, Clock.fixed(ADESSO, ZoneOffset.UTC));

    @Test
    void unTokenEmessoSiVerificaERestituisceLId() {
        String token = servizio.emetti(100042);

        assertThat(token.split("\\.")).hasSize(3);
        assertThat(servizio.verifica(token)).isEqualTo(100042);
    }

    @Test
    void unTokenConIlContenutoAlteratoVieneRifiutato() {
        String[] parti = servizio.emetti(100042).split("\\.");
        String falso = Base64.getUrlEncoder().withoutPadding().encodeToString(
                "{\"sub\":\"100000\",\"iat\":0,\"exp\":9999999999}".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> servizio.verifica(parti[0] + "." + falso + "." + parti[2]))
                .isInstanceOf(CredenzialiNonValideException.class);
    }

    @Test
    void unTokenFirmatoConUnAltroSegretoVieneRifiutato() {
        ServizioToken altro = new ServizioToken(SEGRETO + "-diverso", DURATA, Clock.fixed(ADESSO, ZoneOffset.UTC));

        assertThatThrownBy(() -> servizio.verifica(altro.emetti(100042)))
                .isInstanceOf(CredenzialiNonValideException.class);
    }

    @Test
    void unTokenScadutoVieneRifiutato() {
        String token = servizio.emetti(100042);
        ServizioToken piuTardi = new ServizioToken(SEGRETO, DURATA,
                Clock.fixed(ADESSO.plus(DURATA).plusSeconds(1), ZoneOffset.UTC));

        assertThatThrownBy(() -> piuTardi.verifica(token))
                .isInstanceOf(CredenzialiNonValideException.class)
                .hasMessageContaining("scaduto");
    }

    @Test
    void unTokenSenzaFirmaOMalformatoVieneRifiutato() {
        String[] parti = servizio.emetti(100042).split("\\.");
        String algNone = Base64.getUrlEncoder().withoutPadding().encodeToString(
                "{\"alg\":\"none\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));

        assertThatThrownBy(() -> servizio.verifica(algNone + "." + parti[1] + "."))
                .isInstanceOf(CredenzialiNonValideException.class);
        assertThatThrownBy(() -> servizio.verifica("non-e-un-token"))
                .isInstanceOf(CredenzialiNonValideException.class);
        assertThatThrownBy(() -> servizio.verifica(parti[0] + "." + parti[1] + ".!!!"))
                .isInstanceOf(CredenzialiNonValideException.class);
    }

    @Test
    void unSegretoTroppoCortoBloccaLAvvio() {
        assertThatThrownBy(() -> new ServizioToken("corto", DURATA, Clock.systemUTC()))
                .isInstanceOf(IllegalStateException.class);
    }
}
