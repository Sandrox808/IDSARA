package it.hackathonARA.hackathon.hEntity;

import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Test del Builder di {@link NuovoHackathon}: valori obbligatori, facoltativi, coerenza delle date,
 * premio in denaro e staff.
 */
class NuovoHackathonTest {

    private static final OffsetDateTime FINE_ISCRIZIONI = OffsetDateTime.of(2027, 3, 1, 23, 59, 0, 0, ZoneOffset.UTC);
    private static final OffsetDateTime INIZIO = OffsetDateTime.of(2027, 3, 10, 9, 0, 0, 0, ZoneOffset.UTC);
    private static final OffsetDateTime FINE = OffsetDateTime.of(2027, 3, 12, 18, 0, 0, 0, ZoneOffset.UTC);
    private static final int ORGANIZZATORE = 100000;
    private static final int GIUDICE = 100001;
    private static final int MENTORE = 100002;

    /** Builder con tutti i campi obbligatori validi e nessun campo facoltativo. */
    private NuovoHackathon.Builder builderValido() {
        return NuovoHackathon.builder()
                .organizzatore(ORGANIZZATORE)
                .nome("HackHub 2027")
                .fineIscrizioni(FINE_ISCRIZIONI)
                .periodo(INIZIO, FINE)
                .dimensioneTeamMassima(4)
                .premio(new BigDecimal("1000.00"))
                .giudice(GIUDICE)
                .mentore(MENTORE);
    }

    @Test
    void costruisceConISoliCampiObbligatori() {
        NuovoHackathon hackathon = builderValido().build();

        assertThat(hackathon.nome()).isEqualTo("HackHub 2027");
        assertThat(hackathon.idOrganizzatore()).isEqualTo(ORGANIZZATORE);
        assertThat(hackathon.dataInizio()).isEqualTo(INIZIO);
        assertThat(hackathon.dimensioneTeamMassima()).isEqualTo(4);
        assertThat(hackathon.premio()).isEqualByComparingTo("1000");
        assertThat(hackathon.idGiudice()).isEqualTo(GIUDICE);
        assertThat(hackathon.idMentori()).containsExactly(MENTORE);
        assertThat(hackathon.regolamento()).isNull();
        assertThat(hackathon.luogo()).isNull();
    }

    @Test
    void pulisceITestiETrattaIFacoltativiVuotiComeAssenti() {
        NuovoHackathon hackathon = builderValido()
                .nome("  HackHub 2027  ")
                .luogo("  Camerino ")
                .regolamento("   ")
                .build();

        assertThat(hackathon.nome()).isEqualTo("HackHub 2027");
        assertThat(hackathon.luogo()).isEqualTo("Camerino");
        assertThat(hackathon.regolamento()).isNull();
    }

    @Test
    void lOrdineDeiPassiNonConta() {
        NuovoHackathon hackathon = NuovoHackathon.builder()
                .mentore(MENTORE)
                .dimensioneTeamMassima(3)
                .giudice(GIUDICE)
                .periodo(INIZIO, FINE)
                .premio(new BigDecimal("250.50"))
                .nome("Inverso")
                .fineIscrizioni(INIZIO)
                .organizzatore(ORGANIZZATORE)
                .build();

        assertThat(hackathon.nome()).isEqualTo("Inverso");
        assertThat(hackathon.premio()).isEqualByComparingTo("250.50");
        assertThat(hackathon.dataFineIscrizione()).isEqualTo(INIZIO);
    }

    @Test
    void piuMentoriSenzaDoppioniEListaNonModificabile() {
        NuovoHackathon hackathon = builderValido()
                .mentore(100003)
                .mentori(List.of(100004, MENTORE))
                .build();

        assertThat(hackathon.idMentori()).containsExactly(MENTORE, 100003, 100004);
        assertThatThrownBy(() -> hackathon.idMentori().add(1)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void rifiutaInizioNonPrecedenteAllaFine() {
        assertThatThrownBy(() -> builderValido().periodo(FINE, INIZIO).build())
                .isInstanceOf(DatiNonValidiException.class)
                .hasMessageContaining("la data di inizio deve precedere la data di fine");
    }

    @Test
    void rifiutaIscrizioniCheChiudonoDopoLInizio() {
        assertThatThrownBy(() -> builderValido().fineIscrizioni(INIZIO.plusHours(1)).build())
                .isInstanceOf(DatiNonValidiException.class)
                .hasMessageContaining("le iscrizioni devono chiudersi entro l'inizio");
    }

    @Test
    void rifiutaTestoTroppoLungo() {
        assertThatThrownBy(() -> builderValido().luogo("x".repeat(151)).build())
                .isInstanceOf(DatiNonValidiException.class)
                .hasMessageContaining("'luogo' supera i 150 caratteri");
    }

    @Test
    void rifiutaPremiNonValidi() {
        assertThatThrownBy(() -> builderValido().premio(BigDecimal.ZERO).build())
                .hasMessageContaining("maggiore di zero");
        assertThatThrownBy(() -> builderValido().premio(new BigDecimal("10.005")).build())
                .hasMessageContaining("al massimo due decimali");
        assertThatThrownBy(() -> builderValido().premio(new BigDecimal("100000000")).build())
                .hasMessageContaining("non può superare");
    }

    @Test
    void rifiutaRuoliSovrapposti() {
        assertThatThrownBy(() -> builderValido().mentore(GIUDICE).build())
                .isInstanceOf(DatiNonValidiException.class)
                .hasMessageContaining("il Giudice non può essere anche Mentore");
        assertThatThrownBy(() -> builderValido().giudice(ORGANIZZATORE).build())
                .isInstanceOf(DatiNonValidiException.class)
                .hasMessageContaining("l'Organizzatore non può essere anche Giudice o Mentore");
    }

    @Test
    void unBuilderVuotoRiportaTuttiGliErroriInsieme() {
        assertThatThrownBy(() -> NuovoHackathon.builder().build())
                .isInstanceOf(DatiNonValidiException.class)
                .hasMessageContaining("organizzatore mancante")
                .hasMessageContaining("'nome' è obbligatorio")
                .hasMessageContaining("fine iscrizioni è obbligatoria")
                .hasMessageContaining("inizio e di fine sono obbligatorie")
                .hasMessageContaining("dimensione massima del team deve essere almeno 1")
                .hasMessageContaining("il premio in denaro è obbligatorio")
                .hasMessageContaining("il Giudice è obbligatorio")
                .hasMessageContaining("serve almeno un Mentore");
    }

    @Test
    void ilRecordPubblicoParteDaInIscrizione() {
        HackathonPubblicoRecord pubblico = builderValido().build().comeRecordPubblico(42);

        assertThat(pubblico.id()).isEqualTo(42);
        assertThat(pubblico.stato()).isEqualTo(StatoHackathon.IN_ISCRIZIONE);
        assertThat(pubblico.dataFine()).isEqualTo(FINE);
        assertThat(pubblico.premio()).isEqualByComparingTo("1000");
    }
}
