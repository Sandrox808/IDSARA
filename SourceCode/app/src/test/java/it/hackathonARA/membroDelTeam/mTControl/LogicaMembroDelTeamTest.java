package it.hackathonARA.membroDelTeam.mTControl;

import it.hackathonARA.condiviso.ClasseUtente;
import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.team.tEntity.IscrizioneDao;
import it.hackathonARA.sottomissione.sEntity.SottomissioneDao;
import it.hackathonARA.sottomissione.sEntity.SottomissioneRecord;
import it.hackathonARA.team.tEntity.TeamDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test di iscrizione del team e gestione delle sottomissioni.
 * L'orologio è fisso, così le scadenze sono prevedibili.
 */
class LogicaMembroDelTeamTest {

    private static final int ID_MEMBRO = 2;
    private static final int ID_TEAM = 50;
    private static final int ID_HACKATHON = 10;
    private static final OffsetDateTime ADESSO = OffsetDateTime.of(2026, 12, 14, 12, 0, 0, 0, ZoneOffset.UTC);

    private final UtenteDao utenteDao = mock(UtenteDao.class);
    private final TeamDao teamDao = mock(TeamDao.class);
    private final HackathonDao hackathonDao = mock(HackathonDao.class);
    private final IscrizioneDao iscrizioneDao = mock(IscrizioneDao.class);
    private final SottomissioneDao sottomissioneDao = mock(SottomissioneDao.class);
    private final Clock orologio = Clock.fixed(ADESSO.toInstant(), ZoneOffset.UTC);
    private final VerificaRuolo verificaRuolo = new VerificaRuolo(utenteDao, teamDao, hackathonDao);

    private final LogicaIscrizioneHackathon iscrizione =
            new LogicaIscrizioneHackathon(verificaRuolo, hackathonDao, iscrizioneDao, teamDao, orologio);
    private final LogicaSottomissione sottomissione =
            new LogicaSottomissione(verificaRuolo, hackathonDao, iscrizioneDao, sottomissioneDao, orologio);

    @BeforeEach
    void esisteUnMembroDelTeam() {
        when(utenteDao.trovaPerId(ID_MEMBRO)).thenReturn(Optional.of(new UtenteRecord(
                ID_MEMBRO, ClasseUtente.MEMBRO_DEL_TEAM, "Anna", "anna", "anna@test.it", "password1")));
        when(teamDao.trovaIdTeamDiUtente(ID_MEMBRO)).thenReturn(Optional.of(ID_TEAM));
    }

    /** Hackathon con scadenza iscrizioni tra un giorno e fine tra tre giorni, max 4 membri. */
    private void esisteHackathon(StatoHackathon stato, OffsetDateTime fineIscrizioni, OffsetDateTime fine) {
        when(hackathonDao.trovaPerId(ID_HACKATHON)).thenReturn(Optional.of(new HackathonPubblicoRecord(
                ID_HACKATHON, "Hack", stato, ADESSO.plusDays(2), fineIscrizioni, fine, "Camerino", new BigDecimal("1000.00"), 4)));
    }

    // ---------------------------------------------------------------- Iscrivi team

    @Test
    void ilTeamSiIscriveSeLeIscrizioniSonoAperte() {
        esisteHackathon(StatoHackathon.IN_ISCRIZIONE, ADESSO.plusDays(1), ADESSO.plusDays(3));
        when(teamDao.contaMembri(ID_TEAM)).thenReturn(3);

        iscrizione.iscriviTeam(ID_MEMBRO, ID_HACKATHON);

        verify(iscrizioneDao).inserisci(ID_TEAM, ID_HACKATHON);
    }

    @Test
    void nonCiSiIscriveSeLHackathonNonEInIscrizione() {
        esisteHackathon(StatoHackathon.IN_CORSO, ADESSO.plusDays(1), ADESSO.plusDays(3));

        assertThatThrownBy(() -> iscrizione.iscriviTeam(ID_MEMBRO, ID_HACKATHON))
                .isInstanceOf(OperazioneNonConsentitaException.class);
        verify(iscrizioneDao, never()).inserisci(anyInt(), anyInt());
    }

    @Test
    void nonCiSiIscriveDopoLaScadenza() {
        esisteHackathon(StatoHackathon.IN_ISCRIZIONE, ADESSO.minusMinutes(1), ADESSO.plusDays(3));

        assertThatThrownBy(() -> iscrizione.iscriviTeam(ID_MEMBRO, ID_HACKATHON))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("scadenza");
    }

    @Test
    void unTeamTroppoGrandeNonSiIscrive() {
        esisteHackathon(StatoHackathon.IN_ISCRIZIONE, ADESSO.plusDays(1), ADESSO.plusDays(3));
        when(teamDao.contaMembri(ID_TEAM)).thenReturn(5);

        assertThatThrownBy(() -> iscrizione.iscriviTeam(ID_MEMBRO, ID_HACKATHON))
                .isInstanceOf(OperazioneNonConsentitaException.class);
    }

    @Test
    void unTeamNonSiIscriveDueVolte() {
        esisteHackathon(StatoHackathon.IN_ISCRIZIONE, ADESSO.plusDays(1), ADESSO.plusDays(3));
        when(iscrizioneDao.esiste(ID_TEAM, ID_HACKATHON)).thenReturn(true);

        assertThatThrownBy(() -> iscrizione.iscriviTeam(ID_MEMBRO, ID_HACKATHON))
                .isInstanceOf(OperazioneNonConsentitaException.class);
    }

    // ---------------------------------------------------------------- Sottomissioni

    @Test
    void ilTeamIscrittoInviaLaSottomissioneDuranteLHackathon() {
        esisteHackathon(StatoHackathon.IN_CORSO, ADESSO.minusDays(2), ADESSO.plusDays(1));
        when(iscrizioneDao.esiste(ID_TEAM, ID_HACKATHON)).thenReturn(true);
        when(sottomissioneDao.trova(ID_TEAM, ID_HACKATHON)).thenReturn(Optional.empty());

        sottomissione.inviaSottomissione(ID_MEMBRO, ID_HACKATHON, "https://github.com/alfa/progetto");

        verify(sottomissioneDao).inserisci(ID_TEAM, ID_HACKATHON, "https://github.com/alfa/progetto", ADESSO);
    }

    @Test
    void unTeamNonIscrittoNonPuoInviare() {
        when(iscrizioneDao.esiste(ID_TEAM, ID_HACKATHON)).thenReturn(false);

        assertThatThrownBy(() -> sottomissione.inviaSottomissione(ID_MEMBRO, ID_HACKATHON, "link"))
                .isInstanceOf(OperazioneNonConsentitaException.class);
    }

    @Test
    void nonSiAggiornaDopoLaScadenza() {
        esisteHackathon(StatoHackathon.IN_CORSO, ADESSO.minusDays(3), ADESSO.minusSeconds(1));
        when(iscrizioneDao.esiste(ID_TEAM, ID_HACKATHON)).thenReturn(true);

        assertThatThrownBy(() -> sottomissione.aggiornaSottomissione(ID_MEMBRO, ID_HACKATHON, "nuovo link"))
                .isInstanceOf(OperazioneNonConsentitaException.class);
        verify(sottomissioneDao, never()).aggiorna(anyInt(), anyInt(), anyString(), any());
    }

    @Test
    void nonSiAggiornaUnaSottomissioneMaiInviata() {
        esisteHackathon(StatoHackathon.IN_CORSO, ADESSO.minusDays(2), ADESSO.plusDays(1));
        when(iscrizioneDao.esiste(ID_TEAM, ID_HACKATHON)).thenReturn(true);
        when(sottomissioneDao.aggiorna(ID_TEAM, ID_HACKATHON, "nuovo link", ADESSO)).thenReturn(0);

        assertThatThrownBy(() -> sottomissione.aggiornaSottomissione(ID_MEMBRO, ID_HACKATHON, "nuovo link"))
                .isInstanceOf(RisorsaNonTrovataException.class);
    }

    @Test
    void unaSecondaSottomissioneVieneRifiutata() {
        esisteHackathon(StatoHackathon.IN_CORSO, ADESSO.minusDays(2), ADESSO.plusDays(1));
        when(iscrizioneDao.esiste(ID_TEAM, ID_HACKATHON)).thenReturn(true);
        when(sottomissioneDao.trova(ID_TEAM, ID_HACKATHON)).thenReturn(Optional.of(
                new SottomissioneRecord(ID_TEAM, ID_HACKATHON, "link", null, null, ADESSO.minusHours(1))));

        assertThatThrownBy(() -> sottomissione.inviaSottomissione(ID_MEMBRO, ID_HACKATHON, "altro link"))
                .isInstanceOf(OperazioneNonConsentitaException.class);
    }
}
