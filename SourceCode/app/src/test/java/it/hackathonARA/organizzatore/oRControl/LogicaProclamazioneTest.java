package it.hackathonARA.organizzatore.oRControl;

import it.hackathonARA.condiviso.ClasseUtente;
import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.hackathon.hControl.EventoHackathon;
import it.hackathonARA.hackathon.hControl.NotificatoreHackathon;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;
import it.hackathonARA.organizzatore.oRBoundary.SistemaPagamento;
import it.hackathonARA.sottomissione.sEntity.SottomissioneDao;
import it.hackathonARA.sottomissione.sEntity.SottomissioneDao.ConteggioValutazioni;
import it.hackathonARA.sottomissione.sEntity.SottomissioneRecord;
import it.hackathonARA.team.tEntity.TeamDao;
import it.hackathonARA.team.tEntity.TeamRecord;
import it.hackathonARA.utenteRegistrato.uREntity.NotificaDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Test del caso d'uso Proclama vincitore e dell'osservatore che eroga il premio.
 */
class LogicaProclamazioneTest {

    private static final int ID_ORGANIZZATORE = 100000;
    private static final int ID_HACKATHON = 1;
    private static final int ID_TEAM = 50;
    private static final OffsetDateTime ADESSO = OffsetDateTime.of(2026, 12, 14, 12, 0, 0, 0, ZoneOffset.UTC);

    private final UtenteDao utenteDao = mock(UtenteDao.class);
    private final HackathonDao hackathonDao = mock(HackathonDao.class);
    private final SottomissioneDao sottomissioneDao = mock(SottomissioneDao.class);
    private final TeamDao teamDao = mock(TeamDao.class);
    private final NotificatoreHackathon notificatore = mock(NotificatoreHackathon.class);
    private final VerificaRuolo verificaRuolo = new VerificaRuolo(utenteDao, teamDao, hackathonDao);

    private final LogicaProclamazione logica =
            new LogicaProclamazione(verificaRuolo, hackathonDao, sottomissioneDao, teamDao, notificatore);

    @BeforeEach
    void esisteLOrganizzatoreConIlSuoHackathon() {
        when(utenteDao.trovaPerId(ID_ORGANIZZATORE)).thenReturn(Optional.of(new UtenteRecord(
                ID_ORGANIZZATORE, ClasseUtente.ORGANIZZATORE, "Org", "org", "org@test.it", "password1")));
        when(hackathonDao.trovaOrganizzatore(ID_HACKATHON)).thenReturn(Optional.of(ID_ORGANIZZATORE));
        when(teamDao.trovaPerId(ID_TEAM)).thenReturn(Optional.of(new TeamRecord(ID_TEAM, "Alfa")));
    }

    private void hackathonIn(StatoHackathon stato) {
        when(hackathonDao.trovaPerId(ID_HACKATHON)).thenReturn(Optional.of(new HackathonPubblicoRecord(
                ID_HACKATHON, "HackHub", stato, ADESSO.minusDays(5), ADESSO.minusDays(6), ADESSO.minusDays(1),
                null, new BigDecimal("1500.00"), 4)));
    }

    private void sottomissioni(int totali, int daValutare) {
        when(sottomissioneDao.contaValutazioni(ID_HACKATHON)).thenReturn(new ConteggioValutazioni(totali, daValutare));
    }

    private void ilTeamHaConsegnato() {
        when(sottomissioneDao.trova(ID_TEAM, ID_HACKATHON)).thenReturn(Optional.of(
                new SottomissioneRecord(ID_TEAM, ID_HACKATHON, "repo", 9, "Ottimo", ADESSO.minusDays(2))));
    }

    @Test
    void proclamaConcludeLHackathonEAvvisaGliOsservatori() {
        hackathonIn(StatoHackathon.IN_VALUTAZIONE);
        sottomissioni(3, 0);
        ilTeamHaConsegnato();
        when(hackathonDao.concludi(ID_HACKATHON, ID_TEAM)).thenReturn(true);

        TeamRecord vincitore = logica.proclamaVincitore(ID_ORGANIZZATORE, ID_HACKATHON, ID_TEAM);

        assertThat(vincitore.nome()).isEqualTo("Alfa");
        ArgumentCaptor<EventoHackathon> evento = ArgumentCaptor.forClass(EventoHackathon.class);
        verify(notificatore).notifica(evento.capture());
        assertThat(evento.getValue().tipo()).isEqualTo(EventoHackathon.Tipo.VINCITORE_PROCLAMATO);
        assertThat(evento.getValue().idTeamVincitore()).isEqualTo(ID_TEAM);
        assertThat(evento.getValue().premio()).isEqualByComparingTo("1500");
    }

    @Test
    void nonSiProclamaSeMancanoValutazioni() {
        hackathonIn(StatoHackathon.IN_VALUTAZIONE);
        sottomissioni(3, 1);

        assertThatThrownBy(() -> logica.proclamaVincitore(ID_ORGANIZZATORE, ID_HACKATHON, ID_TEAM))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("deve ancora valutare 1 sottomissioni su 3");
        verify(hackathonDao, never()).concludi(anyInt(), anyInt());
        verify(notificatore, never()).notifica(any());
    }

    @Test
    void nonSiProclamaSenzaSottomissioni() {
        hackathonIn(StatoHackathon.IN_VALUTAZIONE);
        sottomissioni(0, 0);

        assertThatThrownBy(() -> logica.proclamaVincitore(ID_ORGANIZZATORE, ID_HACKATHON, ID_TEAM))
                .hasMessageContaining("Nessun team ha consegnato");
    }

    @Test
    void ilVincitoreDeveAverConsegnato() {
        hackathonIn(StatoHackathon.IN_VALUTAZIONE);
        sottomissioni(2, 0);
        when(sottomissioneDao.trova(ID_TEAM, ID_HACKATHON)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> logica.proclamaVincitore(ID_ORGANIZZATORE, ID_HACKATHON, ID_TEAM))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("non ha consegnato");
    }

    @Test
    void siProclamaSoloInValutazione() {
        hackathonIn(StatoHackathon.IN_CORSO);

        assertThatThrownBy(() -> logica.proclamaVincitore(ID_ORGANIZZATORE, ID_HACKATHON, ID_TEAM))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("in valutazione");
        verify(sottomissioneDao, never()).contaValutazioni(anyInt());
    }

    @Test
    void unSecondoVincitoreNonSiPuoProclamare() {
        hackathonIn(StatoHackathon.CONCLUSO);

        assertThatThrownBy(() -> logica.proclamaVincitore(ID_ORGANIZZATORE, ID_HACKATHON, ID_TEAM))
                .isInstanceOf(OperazioneNonConsentitaException.class);
        verify(notificatore, never()).notifica(any());
    }

    // ---------------------------------------------------------------- Osservatore ErogazionePremio

    @Test
    void lErogazionePagaIlPremioSoloAllaProclamazione() {
        SistemaPagamento pagamento = mock(SistemaPagamento.class);
        NotificaDao notificaDao = mock(NotificaDao.class);
        ErogazionePremio erogazione = new ErogazionePremio(pagamento, notificaDao);
        when(pagamento.erogaPremio(anyInt(), anyString(), any(), anyString())).thenReturn("SIM-1");
        HackathonPubblicoRecord hackathon = new HackathonPubblicoRecord(ID_HACKATHON, "HackHub",
                StatoHackathon.IN_VALUTAZIONE, ADESSO, ADESSO, ADESSO, null, new BigDecimal("1500.00"), 4);

        erogazione.aggiorna(EventoHackathon.cambioStato(hackathon, StatoHackathon.IN_VALUTAZIONE));
        verifyNoInteractions(pagamento);

        erogazione.aggiorna(EventoHackathon.vincitoreProclamato(hackathon, ID_TEAM, "Alfa"));
        verify(pagamento).erogaPremio(eq(ID_TEAM), eq("Alfa"), eq(new BigDecimal("1500.00")), contains("HackHub"));
        verify(notificaDao).notificaMembriTeam(eq(ID_TEAM), eq(ID_HACKATHON), contains("SIM-1"));
    }

    @Test
    void ilPagamentoSimulatoRestituisceUnaTransazione() {
        String transazione = new it.hackathonARA.organizzatore.oRBoundary.PagamentoSimulato()
                .erogaPremio(ID_TEAM, "Alfa", new BigDecimal("10"), "prova");

        assertThat(transazione).startsWith("SIM-");
    }
}
