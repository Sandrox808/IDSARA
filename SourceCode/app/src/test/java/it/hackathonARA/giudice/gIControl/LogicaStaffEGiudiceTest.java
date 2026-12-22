package it.hackathonARA.giudice.gIControl;

import it.hackathonARA.condiviso.ClasseUtente;
import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;
import it.hackathonARA.membroDelloStaff.mSControl.LogicaConsultazioneStaff;
import it.hackathonARA.sottomissione.sEntity.SottomissioneDao;
import it.hackathonARA.sottomissione.sEntity.SottomissioneRecord;
import it.hackathonARA.team.tEntity.IscrizioneDao;
import it.hackathonARA.team.tEntity.TeamDao;
import it.hackathonARA.team.tEntity.TeamRecord;
import it.hackathonARA.utenteRegistrato.uRControl.LogicaNotifiche;
import it.hackathonARA.utenteRegistrato.uREntity.NotificaDao;
import it.hackathonARA.utenteRegistrato.uREntity.NotificaRecord;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteRecord;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test di valutazione del Giudice, consultazioni dello staff (sottomissioni e team iscritti)
 * e lettura delle notifiche.
 */
class LogicaStaffEGiudiceTest {

    private static final int ID_GIUDICE = 100001;
    private static final int ID_MENTORE = 100002;
    private static final int ID_MEMBRO = 100010;
    private static final int ID_HACKATHON = 1;
    private static final int ID_ALTRO_HACKATHON = 2;
    private static final int ID_TEAM = 50;
    private static final OffsetDateTime ADESSO = OffsetDateTime.of(2026, 12, 14, 12, 0, 0, 0, ZoneOffset.UTC);

    private final UtenteDao utenteDao = mock(UtenteDao.class);
    private final HackathonDao hackathonDao = mock(HackathonDao.class);
    private final SottomissioneDao sottomissioneDao = mock(SottomissioneDao.class);
    private final NotificaDao notificaDao = mock(NotificaDao.class);
    private final IscrizioneDao iscrizioneDao = mock(IscrizioneDao.class);
    private final VerificaRuolo verificaRuolo = new VerificaRuolo(utenteDao, mock(TeamDao.class), hackathonDao);

    private final LogicaValutazione valutazione = new LogicaValutazione(verificaRuolo, hackathonDao, sottomissioneDao);
    private final LogicaConsultazioneStaff consultazione =
            new LogicaConsultazioneStaff(verificaRuolo, hackathonDao, sottomissioneDao, iscrizioneDao);
    private final LogicaNotifiche notifiche = new LogicaNotifiche(verificaRuolo, notificaDao);

    private void esisteUtente(int id, ClasseUtente classe) {
        when(utenteDao.trovaPerId(id)).thenReturn(Optional.of(
                new UtenteRecord(id, classe, "Nome", "pubblico", id + "@test.it", "password1")));
    }

    private void esisteHackathon(int id, StatoHackathon stato, int idGiudice) {
        when(hackathonDao.trovaOrganizzatore(id)).thenReturn(Optional.of(100000));
        when(hackathonDao.trovaGiudice(id)).thenReturn(Optional.of(idGiudice));
        when(hackathonDao.trovaPerId(id)).thenReturn(Optional.of(new HackathonPubblicoRecord(id, "Hack", stato,
                ADESSO, ADESSO, ADESSO, null, new BigDecimal("100"), 4)));
    }

    // ---------------------------------------------------------------- Valuta sottomissione

    @Test
    void ilGiudiceValutaInValutazione() {
        esisteUtente(ID_GIUDICE, ClasseUtente.GIUDICE);
        esisteHackathon(ID_HACKATHON, StatoHackathon.IN_VALUTAZIONE, ID_GIUDICE);
        when(sottomissioneDao.valuta(ID_TEAM, ID_HACKATHON, 8, "Buon lavoro")).thenReturn(1);

        valutazione.valutaSottomissione(ID_GIUDICE, ID_HACKATHON, ID_TEAM, 8, "Buon lavoro");

        verify(sottomissioneDao).valuta(ID_TEAM, ID_HACKATHON, 8, "Buon lavoro");
    }

    @Test
    void nonSiValutaPrimaDellaFineDellHackathon() {
        esisteUtente(ID_GIUDICE, ClasseUtente.GIUDICE);
        esisteHackathon(ID_HACKATHON, StatoHackathon.IN_CORSO, ID_GIUDICE);

        assertThatThrownBy(() -> valutazione.valutaSottomissione(ID_GIUDICE, ID_HACKATHON, ID_TEAM, 8, "ok"))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("in valutazione");
        verify(sottomissioneDao, never()).valuta(anyInt(), anyInt(), anyInt(), anyString());
    }

    @Test
    void unGiudiceNonValutaGliHackathonDiAltri() {
        esisteUtente(ID_GIUDICE, ClasseUtente.GIUDICE);
        esisteHackathon(ID_ALTRO_HACKATHON, StatoHackathon.IN_VALUTAZIONE, 999);

        assertThatThrownBy(() -> valutazione.valutaSottomissione(ID_GIUDICE, ID_ALTRO_HACKATHON, ID_TEAM, 8, "ok"))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("Non sei il Giudice");
    }

    @Test
    void nonSiValutaUnaSottomissioneInesistente() {
        esisteUtente(ID_GIUDICE, ClasseUtente.GIUDICE);
        esisteHackathon(ID_HACKATHON, StatoHackathon.IN_VALUTAZIONE, ID_GIUDICE);
        when(sottomissioneDao.valuta(ID_TEAM, ID_HACKATHON, 8, "ok")).thenReturn(0);

        assertThatThrownBy(() -> valutazione.valutaSottomissione(ID_GIUDICE, ID_HACKATHON, ID_TEAM, 8, "ok"))
                .isInstanceOf(RisorsaNonTrovataException.class);
    }

    // ---------------------------------------------------------------- Consultazioni dello staff

    @Test
    void loStaffVedeLeSottomissioniDeiSuoiHackathon() {
        esisteUtente(ID_MENTORE, ClasseUtente.MENTORE);
        esisteHackathon(ID_HACKATHON, StatoHackathon.IN_CORSO, ID_GIUDICE);
        when(hackathonDao.eStaff(ID_MENTORE, ID_HACKATHON)).thenReturn(true);
        List<SottomissioneRecord> attese = List.of(new SottomissioneRecord(ID_TEAM, ID_HACKATHON, "repo", null, null, ADESSO));
        when(sottomissioneDao.elencaPerHackathon(ID_HACKATHON)).thenReturn(attese);

        assertThat(consultazione.visualizzaSottomissioni(ID_MENTORE, ID_HACKATHON)).isEqualTo(attese);
    }

    @Test
    void loStaffNonVedeLeSottomissioniDiAltriHackathon() {
        esisteUtente(ID_MENTORE, ClasseUtente.MENTORE);
        esisteHackathon(ID_ALTRO_HACKATHON, StatoHackathon.IN_CORSO, ID_GIUDICE);
        when(hackathonDao.eStaff(ID_MENTORE, ID_ALTRO_HACKATHON)).thenReturn(false);

        assertThatThrownBy(() -> consultazione.visualizzaSottomissioni(ID_MENTORE, ID_ALTRO_HACKATHON))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("Non sei assegnato");
        verify(sottomissioneDao, never()).elencaPerHackathon(anyInt());
    }

    @Test
    void unMembroDelTeamNonEStaff() {
        esisteUtente(ID_MEMBRO, ClasseUtente.MEMBRO_DEL_TEAM);

        assertThatThrownBy(() -> consultazione.visualizzaHackathonAssegnati(ID_MEMBRO))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("staff");
    }

    @Test
    void loStaffVedeITeamIscrittiAiSuoiHackathon() {
        esisteUtente(ID_MENTORE, ClasseUtente.MENTORE);
        esisteHackathon(ID_HACKATHON, StatoHackathon.IN_CORSO, ID_GIUDICE);
        when(hackathonDao.eStaff(ID_MENTORE, ID_HACKATHON)).thenReturn(true);
        List<TeamRecord> attesi = List.of(new TeamRecord(ID_TEAM, "Alfa"), new TeamRecord(ID_TEAM + 1, "Beta"));
        when(iscrizioneDao.elencaTeam(ID_HACKATHON)).thenReturn(attesi);

        assertThat(consultazione.visualizzaTeamIscritti(ID_MENTORE, ID_HACKATHON)).isEqualTo(attesi);
    }

    @Test
    void loStaffNonVedeITeamDiAltriHackathon() {
        esisteUtente(ID_MENTORE, ClasseUtente.MENTORE);
        esisteHackathon(ID_ALTRO_HACKATHON, StatoHackathon.IN_CORSO, ID_GIUDICE);
        when(hackathonDao.eStaff(ID_MENTORE, ID_ALTRO_HACKATHON)).thenReturn(false);

        assertThatThrownBy(() -> consultazione.visualizzaTeamIscritti(ID_MENTORE, ID_ALTRO_HACKATHON))
                .isInstanceOf(OperazioneNonConsentitaException.class);
        verify(iscrizioneDao, never()).elencaTeam(anyInt());
    }

    // ---------------------------------------------------------------- Notifiche

    @Test
    void leNotificheSiLeggonoESiSegnanoComeLette() {
        esisteUtente(ID_MEMBRO, ClasseUtente.MEMBRO_DEL_TEAM);
        List<NotificaRecord> attese = List.of(new NotificaRecord(1, ID_HACKATHON, "ciao", false, ADESSO));
        when(notificaDao.elencaPerDestinatario(ID_MEMBRO)).thenReturn(attese);

        assertThat(notifiche.visualizzaNotifiche(ID_MEMBRO)).isEqualTo(attese);

        var ordine = inOrder(notificaDao);
        ordine.verify(notificaDao).elencaPerDestinatario(ID_MEMBRO);
        ordine.verify(notificaDao).segnaComeLette(ID_MEMBRO);
    }
}
