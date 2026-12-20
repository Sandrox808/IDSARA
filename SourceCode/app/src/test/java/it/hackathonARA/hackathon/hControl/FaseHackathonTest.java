package it.hackathonARA.hackathon.hControl;

import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Test del pattern State: operazioni consentite e transizioni di ogni fase.
 * L'hackathon di prova chiude le iscrizioni il 1° marzo e finisce il 12 marzo 2027.
 */
class FaseHackathonTest {

    private static final OffsetDateTime FINE_ISCRIZIONI = OffsetDateTime.of(2027, 3, 1, 0, 0, 0, 0, ZoneOffset.UTC);
    private static final OffsetDateTime INIZIO = OffsetDateTime.of(2027, 3, 10, 0, 0, 0, 0, ZoneOffset.UTC);
    private static final OffsetDateTime FINE = OffsetDateTime.of(2027, 3, 12, 0, 0, 0, 0, ZoneOffset.UTC);

    private HackathonPubblicoRecord hackathon(StatoHackathon stato) {
        return new HackathonPubblicoRecord(1, "Hack", stato, INIZIO, FINE_ISCRIZIONI, FINE,
                null, new BigDecimal("1000"), 4);
    }

    @ParameterizedTest
    @EnumSource(StatoHackathon.class)
    void ogniStatoHaLaSuaFaseEViceversa(StatoHackathon stato) {
        assertThat(FaseHackathon.di(stato).stato()).isEqualTo(stato);
        assertThat(FaseHackathon.di(stato)).isSameAs(FaseHackathon.di(stato));
    }

    // ---------------------------------------------------------------- Transizioni

    @Test
    void ilCicloDiVitaCompletoSegueLOrdineDellaTraccia() {
        FaseHackathon fase = FaseHackathon.di(StatoHackathon.IN_ISCRIZIONE);

        fase = fase.avanza(hackathon(fase.stato()), FINE_ISCRIZIONI);
        assertThat(fase).isInstanceOf(FaseInCorso.class);

        fase = fase.avanza(hackathon(fase.stato()), FINE.plusSeconds(1));
        assertThat(fase).isInstanceOf(FaseValutazione.class);

        fase = fase.concludi();
        assertThat(fase).isInstanceOf(FaseConclusa.class);
    }

    @Test
    void nonSiPartePrimaDellaScadenzaIscrizioni() {
        FaseHackathon iscrizione = FaseHackathon.di(StatoHackathon.IN_ISCRIZIONE);

        assertThatThrownBy(() -> iscrizione.avanza(hackathon(StatoHackathon.IN_ISCRIZIONE), FINE_ISCRIZIONI.minusSeconds(1)))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("scadenza delle iscrizioni");
    }

    @Test
    void nonSiValutaPrimaDellaFine() {
        FaseHackathon inCorso = FaseHackathon.di(StatoHackathon.IN_CORSO);

        assertThatThrownBy(() -> inCorso.avanza(hackathon(StatoHackathon.IN_CORSO), FINE))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("prima della fine");
    }

    @Test
    void dallaValutazioneSiEsceSoloProclamando() {
        FaseHackathon valutazione = FaseHackathon.di(StatoHackathon.IN_VALUTAZIONE);

        assertThatThrownBy(() -> valutazione.avanza(hackathon(StatoHackathon.IN_VALUTAZIONE), FINE.plusDays(5)))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("proclamando il vincitore");
    }

    @Test
    void unHackathonConclusoNonAvanzaENonSiConcludeDiNuovo() {
        FaseHackathon conclusa = FaseHackathon.di(StatoHackathon.CONCLUSO);

        assertThatThrownBy(() -> conclusa.avanza(hackathon(StatoHackathon.CONCLUSO), FINE.plusDays(5)))
                .isInstanceOf(OperazioneNonConsentitaException.class);
        assertThatThrownBy(conclusa::concludi).isInstanceOf(OperazioneNonConsentitaException.class);
    }

    @Test
    void siProclamaSoloInValutazione() {
        assertThatThrownBy(() -> FaseHackathon.di(StatoHackathon.IN_CORSO).concludi())
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("in valutazione");
    }

    // ---------------------------------------------------------------- Operazioni

    @Test
    void iscrizioneSoloInIscrizioneEPrimaDellaScadenza() {
        assertThatCode(() -> FaseHackathon.di(StatoHackathon.IN_ISCRIZIONE)
                .verificaIscrizione(hackathon(StatoHackathon.IN_ISCRIZIONE), FINE_ISCRIZIONI.minusSeconds(1)))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> FaseHackathon.di(StatoHackathon.IN_ISCRIZIONE)
                .verificaIscrizione(hackathon(StatoHackathon.IN_ISCRIZIONE), FINE_ISCRIZIONI))
                .hasMessageContaining("scadenza");
        assertThatThrownBy(() -> FaseHackathon.di(StatoHackathon.IN_CORSO)
                .verificaIscrizione(hackathon(StatoHackathon.IN_CORSO), FINE_ISCRIZIONI.minusDays(1)))
                .hasMessageContaining("non sono aperte");
    }

    @Test
    void consegnaSoloInCorsoEFinoAllaFine() {
        assertThatCode(() -> FaseHackathon.di(StatoHackathon.IN_CORSO)
                .verificaConsegna(hackathon(StatoHackathon.IN_CORSO), FINE))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> FaseHackathon.di(StatoHackathon.IN_CORSO)
                .verificaConsegna(hackathon(StatoHackathon.IN_CORSO), FINE.plusSeconds(1)))
                .hasMessageContaining("scadenza");
        assertThatThrownBy(() -> FaseHackathon.di(StatoHackathon.IN_VALUTAZIONE)
                .verificaConsegna(hackathon(StatoHackathon.IN_VALUTAZIONE), INIZIO))
                .isInstanceOf(OperazioneNonConsentitaException.class);
    }

    @Test
    void valutazioneSoloInValutazione() {
        assertThatCode(() -> FaseHackathon.di(StatoHackathon.IN_VALUTAZIONE).verificaValutazione())
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> FaseHackathon.di(StatoHackathon.IN_CORSO).verificaValutazione())
                .isInstanceOf(OperazioneNonConsentitaException.class);
    }

    @Test
    void mentoriAggiungibiliInOgniFaseTranneConclusa() {
        for (StatoHackathon stato : new StatoHackathon[]{
                StatoHackathon.IN_ISCRIZIONE, StatoHackathon.IN_CORSO, StatoHackathon.IN_VALUTAZIONE}) {
            assertThatCode(() -> FaseHackathon.di(stato).verificaAggiuntaMentore()).doesNotThrowAnyException();
        }
        assertThatThrownBy(() -> FaseHackathon.di(StatoHackathon.CONCLUSO).verificaAggiuntaMentore())
                .isInstanceOf(OperazioneNonConsentitaException.class);
    }

    @ParameterizedTest
    @EnumSource(StatoHackathon.class)
    void supportoSoloInCorso(StatoHackathon stato) {
        FaseHackathon fase = FaseHackathon.di(stato);
        if (stato == StatoHackathon.IN_CORSO) {
            assertThatCode(fase::verificaSupporto).doesNotThrowAnyException();
        } else {
            assertThatThrownBy(fase::verificaSupporto)
                    .isInstanceOf(OperazioneNonConsentitaException.class)
                    .hasMessageContaining("in corso");
        }
    }

    @ParameterizedTest
    @EnumSource(StatoHackathon.class)
    void segnalazioniInOgniFaseTranneConclusa(StatoHackathon stato) {
        FaseHackathon fase = FaseHackathon.di(stato);
        if (stato == StatoHackathon.CONCLUSO) {
            assertThatThrownBy(fase::verificaSegnalazione).isInstanceOf(OperazioneNonConsentitaException.class);
        } else {
            assertThatCode(fase::verificaSegnalazione).doesNotThrowAnyException();
        }
    }
}
