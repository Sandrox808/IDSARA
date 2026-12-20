package it.hackathonARA.mentore.mEControl;

import it.hackathonARA.condiviso.ClasseUtente;
import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;
import it.hackathonARA.membroDelTeam.mTControl.LogicaRichiestaSupporto;
import it.hackathonARA.mentore.mEBoundary.SistemaCalendar;
import it.hackathonARA.mentore.mEEntity.CallSupportoDao;
import it.hackathonARA.mentore.mEEntity.CallSupportoRecord;
import it.hackathonARA.mentore.mEEntity.RichiestaSupportoDao;
import it.hackathonARA.mentore.mEEntity.RichiestaSupportoRecord;
import it.hackathonARA.mentore.mEEntity.SegnalazioneDao;
import it.hackathonARA.mentore.mEEntity.SegnalazioneRecord;
import it.hackathonARA.mentore.mEEntity.StatoGestione;
import it.hackathonARA.organizzatore.oRControl.LogicaSegnalazioni;
import it.hackathonARA.team.tEntity.IscrizioneDao;
import it.hackathonARA.team.tEntity.TeamDao;
import it.hackathonARA.team.tEntity.TeamRecord;
import it.hackathonARA.utenteRegistrato.uREntity.NotificaDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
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
 * Test dell'iterazione 4: richieste di supporto, call tramite Calendar e segnalazioni.
 */
class LogicaMentoreTest {

    private static final int ID_ORGANIZZATORE = 100000;
    private static final int ID_MENTORE = 100002;
    private static final int ID_ALTRO_MENTORE = 100003;
    private static final int ID_MEMBRO = 100010;
    private static final int ID_HACKATHON = 1;
    private static final int ID_TEAM = 50;
    private static final int ID_RICHIESTA = 7;
    private static final int ID_SEGNALAZIONE = 9;
    private static final OffsetDateTime ADESSO = OffsetDateTime.of(2026, 12, 14, 12, 0, 0, 0, ZoneOffset.UTC);
    private static final OffsetDateTime FINE = ADESSO.plusDays(2);

    private final UtenteDao utenteDao = mock(UtenteDao.class);
    private final TeamDao teamDao = mock(TeamDao.class);
    private final HackathonDao hackathonDao = mock(HackathonDao.class);
    private final IscrizioneDao iscrizioneDao = mock(IscrizioneDao.class);
    private final RichiestaSupportoDao richiestaDao = mock(RichiestaSupportoDao.class);
    private final CallSupportoDao callDao = mock(CallSupportoDao.class);
    private final SegnalazioneDao segnalazioneDao = mock(SegnalazioneDao.class);
    private final NotificaDao notificaDao = mock(NotificaDao.class);
    private final SistemaCalendar calendar = mock(SistemaCalendar.class);
    private final Clock orologio = Clock.fixed(Instant.from(ADESSO), ZoneOffset.UTC);
    private final VerificaRuolo verificaRuolo = new VerificaRuolo(utenteDao, teamDao, hackathonDao);

    private final LogicaSupporto supporto = new LogicaSupporto(verificaRuolo, hackathonDao, richiestaDao, callDao,
            notificaDao, calendar, orologio);
    private final LogicaSegnalazione segnalazione = new LogicaSegnalazione(verificaRuolo, hackathonDao,
            iscrizioneDao, teamDao, segnalazioneDao, notificaDao);
    private final LogicaRichiestaSupporto richiesteTeam = new LogicaRichiestaSupporto(verificaRuolo, hackathonDao,
            iscrizioneDao, richiestaDao, callDao, notificaDao);
    private final LogicaSegnalazioni segnalazioniOrganizzatore =
            new LogicaSegnalazioni(verificaRuolo, segnalazioneDao, notificaDao);

    @BeforeEach
    void esistonoGliUtentiELHackathon() {
        esisteUtente(ID_ORGANIZZATORE, ClasseUtente.ORGANIZZATORE);
        esisteUtente(ID_MENTORE, ClasseUtente.MENTORE);
        esisteUtente(ID_ALTRO_MENTORE, ClasseUtente.MENTORE);
        esisteUtente(ID_MEMBRO, ClasseUtente.MEMBRO_DEL_TEAM);
        when(teamDao.trovaIdTeamDiUtente(ID_MEMBRO)).thenReturn(Optional.of(ID_TEAM));
        when(teamDao.trovaPerId(ID_TEAM)).thenReturn(Optional.of(new TeamRecord(ID_TEAM, "Alfa")));
        when(iscrizioneDao.esiste(ID_TEAM, ID_HACKATHON)).thenReturn(true);
        when(hackathonDao.trovaOrganizzatore(ID_HACKATHON)).thenReturn(Optional.of(ID_ORGANIZZATORE));
        when(hackathonDao.eStaff(ID_MENTORE, ID_HACKATHON)).thenReturn(true);
        when(hackathonDao.eStaff(ID_ALTRO_MENTORE, ID_HACKATHON)).thenReturn(false);
        hackathonIn(StatoHackathon.IN_CORSO);
    }

    private void esisteUtente(int id, ClasseUtente classe) {
        when(utenteDao.trovaPerId(id)).thenReturn(Optional.of(
                new UtenteRecord(id, classe, "Nome", "pubblico" + id, id + "@test.it", "password1")));
    }

    private void hackathonIn(StatoHackathon stato) {
        when(hackathonDao.trovaPerId(ID_HACKATHON)).thenReturn(Optional.of(new HackathonPubblicoRecord(
                ID_HACKATHON, "HackHub", stato, ADESSO.minusDays(1), ADESSO.minusDays(3), FINE,
                null, new BigDecimal("100"), 4)));
    }

    private void richiesta(StatoGestione stato) {
        when(richiestaDao.trova(ID_RICHIESTA)).thenReturn(Optional.of(new RichiestaSupportoRecord(ID_RICHIESTA,
                ID_TEAM, "Alfa", ID_HACKATHON, ID_MEMBRO, "Il database non parte", stato, ADESSO.minusHours(1))));
    }

    // ---------------------------------------------------------------- Membro del Team: richieste

    @Test
    void ilTeamIscrittoChiedeSupportoEIMentoriVengonoAvvisati() {
        when(richiestaDao.inserisci(ID_TEAM, ID_HACKATHON, ID_MEMBRO, "Aiuto")).thenReturn(ID_RICHIESTA);

        assertThat(richiesteTeam.inviaRichiesta(ID_MEMBRO, ID_HACKATHON, "Aiuto")).isEqualTo(ID_RICHIESTA);
        verify(notificaDao).notificaMentori(eq(ID_HACKATHON), contains("Aiuto"));
    }

    @Test
    void ilSupportoSiChiedeSoloAHackathonInCorso() {
        hackathonIn(StatoHackathon.IN_ISCRIZIONE);

        assertThatThrownBy(() -> richiesteTeam.inviaRichiesta(ID_MEMBRO, ID_HACKATHON, "Aiuto"))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("in corso");
        verify(richiestaDao, never()).inserisci(anyInt(), anyInt(), anyInt(), anyString());
    }

    @Test
    void unTeamNonIscrittoNonChiedeSupporto() {
        when(iscrizioneDao.esiste(ID_TEAM, ID_HACKATHON)).thenReturn(false);

        assertThatThrownBy(() -> richiesteTeam.inviaRichiesta(ID_MEMBRO, ID_HACKATHON, "Aiuto"))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("non è iscritto");
    }

    // ---------------------------------------------------------------- Mentore: supporto

    @Test
    void unMentoreDiUnAltroHackathonNonVedeLeRichieste() {
        assertThatThrownBy(() -> supporto.visualizzaRichieste(ID_ALTRO_MENTORE, ID_HACKATHON))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("Non sei un Mentore");
    }

    @Test
    void unMembroDelTeamNonFaIlMentore() {
        assertThatThrownBy(() -> supporto.visualizzaRichieste(ID_MEMBRO, ID_HACKATHON))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("riservata ai Mentori");
    }

    @Test
    void proporreUnaCallPrenotaSulCalendarEAvvisaIlTeam() {
        richiesta(StatoGestione.APERTA);
        OffsetDateTime quando = ADESSO.plusHours(3);
        when(richiestaDao.segnaGestita(ID_RICHIESTA)).thenReturn(true);
        when(calendar.pianificaCall(contains("Alfa"), eq("Il database non parte"), eq(quando)))
                .thenReturn("https://call/1");
        CallSupportoRecord attesa = new CallSupportoRecord(1, ID_RICHIESTA, ID_MENTORE, quando, "https://call/1", ADESSO);
        when(callDao.inserisci(ID_RICHIESTA, ID_MENTORE, quando, "https://call/1")).thenReturn(attesa);

        assertThat(supporto.proponiCall(ID_MENTORE, ID_RICHIESTA, quando)).isEqualTo(attesa);
        verify(notificaDao).notificaMembriTeam(eq(ID_TEAM), eq(ID_HACKATHON), contains("https://call/1"));
    }

    @Test
    void unaRichiestaGiaGestitaNonRiceveUnaSecondaCall() {
        richiesta(StatoGestione.APERTA);
        when(richiestaDao.segnaGestita(ID_RICHIESTA)).thenReturn(false);

        assertThatThrownBy(() -> supporto.proponiCall(ID_MENTORE, ID_RICHIESTA, ADESSO.plusHours(3)))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("già stata gestita");
        verifyNoInteractions(calendar);
    }

    @Test
    void laCallDeveEssereNelFuturoEPrimaDellaFine() {
        richiesta(StatoGestione.APERTA);

        assertThatThrownBy(() -> supporto.proponiCall(ID_MENTORE, ID_RICHIESTA, ADESSO.minusMinutes(1)))
                .isInstanceOf(DatiNonValidiException.class)
                .hasMessageContaining("nel futuro");
        assertThatThrownBy(() -> supporto.proponiCall(ID_MENTORE, ID_RICHIESTA, FINE.plusMinutes(1)))
                .isInstanceOf(DatiNonValidiException.class)
                .hasMessageContaining("entro la fine");
        verifyNoInteractions(calendar);
    }

    @Test
    void unaRichiestaInesistenteDa404() {
        when(richiestaDao.trova(ID_RICHIESTA)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> supporto.proponiCall(ID_MENTORE, ID_RICHIESTA, ADESSO.plusHours(1)))
                .isInstanceOf(RisorsaNonTrovataException.class);
    }

    // ---------------------------------------------------------------- Mentore: segnalazioni

    @Test
    void laSegnalazioneArrivaAllOrganizzatore() {
        when(segnalazioneDao.inserisci(ID_MENTORE, ID_TEAM, ID_HACKATHON, "Plagio")).thenReturn(ID_SEGNALAZIONE);

        assertThat(segnalazione.segnalaTeam(ID_MENTORE, ID_HACKATHON, ID_TEAM, "Plagio")).isEqualTo(ID_SEGNALAZIONE);
        verify(notificaDao).notificaUtente(eq(ID_ORGANIZZATORE), eq(ID_HACKATHON), contains("\"Alfa\""));
    }

    @Test
    void siSegnalaSoloUnTeamIscritto() {
        when(iscrizioneDao.esiste(ID_TEAM, ID_HACKATHON)).thenReturn(false);

        assertThatThrownBy(() -> segnalazione.segnalaTeam(ID_MENTORE, ID_HACKATHON, ID_TEAM, "Plagio"))
                .isInstanceOf(RisorsaNonTrovataException.class);
        verify(segnalazioneDao, never()).inserisci(anyInt(), anyInt(), anyInt(), anyString());
    }

    @Test
    void nonSiSegnalaDopoLaConclusione() {
        hackathonIn(StatoHackathon.CONCLUSO);

        assertThatThrownBy(() -> segnalazione.segnalaTeam(ID_MENTORE, ID_HACKATHON, ID_TEAM, "Plagio"))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("concluso");
    }

    // ---------------------------------------------------------------- Organizzatore: segnalazioni

    private void segnalazioneAperta() {
        when(segnalazioneDao.trova(ID_SEGNALAZIONE)).thenReturn(Optional.of(new SegnalazioneRecord(ID_SEGNALAZIONE,
                ID_MENTORE, "pubblico", ID_TEAM, "Alfa", ID_HACKATHON, "Plagio", StatoGestione.APERTA, ADESSO)));
    }

    @Test
    void lOrganizzatoreGestisceLaSegnalazioneEAvvisaIlMentore() {
        segnalazioneAperta();
        when(segnalazioneDao.segnaGestita(ID_SEGNALAZIONE)).thenReturn(true);

        segnalazioniOrganizzatore.gestisciSegnalazione(ID_ORGANIZZATORE, ID_SEGNALAZIONE);

        verify(notificaDao).notificaUtente(eq(ID_MENTORE), eq(ID_HACKATHON), contains("gestita"));
    }

    @Test
    void unaSegnalazioneSiGestisceUnaVoltaSola() {
        segnalazioneAperta();
        when(segnalazioneDao.segnaGestita(ID_SEGNALAZIONE)).thenReturn(false);

        assertThatThrownBy(() -> segnalazioniOrganizzatore.gestisciSegnalazione(ID_ORGANIZZATORE, ID_SEGNALAZIONE))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("già stata gestita");
        verify(notificaDao, never()).notificaUtente(anyInt(), anyInt(), any());
    }

    @Test
    void soloLOrganizzatoreDellHackathonVedeLeSegnalazioni() {
        assertThatThrownBy(() -> segnalazioniOrganizzatore.visualizzaSegnalazioni(ID_MENTORE, ID_HACKATHON))
                .isInstanceOf(OperazioneNonConsentitaException.class);
        verify(segnalazioneDao, never()).elencaPerHackathon(anyInt());
    }
}
