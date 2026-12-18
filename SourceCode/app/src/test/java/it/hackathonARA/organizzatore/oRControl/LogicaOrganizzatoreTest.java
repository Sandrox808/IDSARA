package it.hackathonARA.organizzatore.oRControl;

import it.hackathonARA.condiviso.ClasseUtente;
import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.hackathon.hControl.EventoHackathon;
import it.hackathonARA.hackathon.hControl.NotificatoreHackathon;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.ModeratoreDao;
import it.hackathonARA.hackathon.hEntity.NuovoHackathon;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;
import it.hackathonARA.team.tEntity.TeamDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteInfoPubblicheRecord;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteRecord;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test dei casi d'uso dell'Organizzatore: Crea hackathon (Builder), Avanza stato (State),
 * Aggiungi mentore. I DAO sono simulati con Mockito, l'ora è fissata al 14 dicembre 2026 alle 12:00 UTC.
 */
class LogicaOrganizzatoreTest {

    private static final int ID_ORGANIZZATORE = 100000;
    private static final int ID_GIUDICE = 100001;
    private static final int ID_MENTORE = 100002;
    private static final int ID_ALTRO_MENTORE = 100003;
    private static final int ID_HACKATHON = 1;
    private static final OffsetDateTime ADESSO = OffsetDateTime.of(2026, 12, 14, 12, 0, 0, 0, ZoneOffset.UTC);

    private final UtenteDao utenteDao = mock(UtenteDao.class);
    private final HackathonDao hackathonDao = mock(HackathonDao.class);
    private final ModeratoreDao moderatoreDao = mock(ModeratoreDao.class);
    private final VerificaRuolo verificaRuolo = new VerificaRuolo(utenteDao, mock(TeamDao.class), hackathonDao);
    private final Clock orologio = Clock.fixed(Instant.from(ADESSO), ZoneOffset.UTC);
    private final NotificatoreHackathon notificatore = mock(NotificatoreHackathon.class);

    private final LogicaCreazioneHackathon creazione =
            new LogicaCreazioneHackathon(verificaRuolo, hackathonDao, moderatoreDao, utenteDao, orologio);
    private final LogicaAvanzamentoHackathon avanzamento =
            new LogicaAvanzamentoHackathon(verificaRuolo, hackathonDao, orologio, notificatore);
    private final LogicaStaffHackathon staff =
            new LogicaStaffHackathon(verificaRuolo, hackathonDao, moderatoreDao, utenteDao);

    private void esisteUtente(int id, ClasseUtente classe) {
        UtenteRecord utente = new UtenteRecord(id, classe, "Nome", "Pubblico" + id, id + "@test.it", "password1");
        when(utenteDao.trovaPerId(id)).thenReturn(Optional.of(utente));
        when(utenteDao.trovaPerMail(id + "@test.it")).thenReturn(Optional.of(utente));
    }

    private void esisteStaffLibero() {
        esisteUtente(ID_ORGANIZZATORE, ClasseUtente.ORGANIZZATORE);
        esisteUtente(ID_GIUDICE, ClasseUtente.REGISTRATO);
        esisteUtente(ID_MENTORE, ClasseUtente.REGISTRATO);
    }

    private DatiNuovoHackathon dati(OffsetDateTime fineIscrizioni) {
        return new DatiNuovoHackathon("HackHub 2027", "Niente plagio.", fineIscrizioni,
                ADESSO.plusDays(10), ADESSO.plusDays(12), "Camerino", new BigDecimal("1000"), 4,
                ID_GIUDICE + "@test.it", List.of(ID_MENTORE + "@test.it"));
    }

    /** Hackathon dell'Organizzatore di prova: iscrizioni chiuse ieri, fine tra due giorni. */
    private void esisteHackathon(StatoHackathon stato) {
        when(hackathonDao.trovaOrganizzatore(ID_HACKATHON)).thenReturn(Optional.of(ID_ORGANIZZATORE));
        when(hackathonDao.trovaPerId(ID_HACKATHON)).thenReturn(Optional.of(new HackathonPubblicoRecord(
                ID_HACKATHON, "Hack", stato, ADESSO.minusHours(1), ADESSO.minusDays(1), ADESSO.plusDays(2),
                null, new BigDecimal("1000"), 4)));
    }

    // ---------------------------------------------------------------- Crea hackathon

    @Test
    void creaHackathonSalvaHackathonGiudiceEMentori() {
        esisteStaffLibero();
        when(hackathonDao.inserisci(any())).thenReturn(ID_HACKATHON);

        HackathonPubblicoRecord creato = creazione.creaHackathon(ID_ORGANIZZATORE, dati(ADESSO.plusDays(5)));

        ArgumentCaptor<NuovoHackathon> salvato = ArgumentCaptor.forClass(NuovoHackathon.class);
        verify(hackathonDao).inserisci(salvato.capture());
        assertThat(salvato.getValue().idOrganizzatore()).isEqualTo(ID_ORGANIZZATORE);
        assertThat(salvato.getValue().idGiudice()).isEqualTo(ID_GIUDICE);
        verify(utenteDao).aggiornaClasse(ID_GIUDICE, ClasseUtente.GIUDICE);
        verify(moderatoreDao).inserisci(ID_MENTORE, ID_HACKATHON);
        verify(utenteDao).aggiornaClasse(ID_MENTORE, ClasseUtente.MENTORE);
        assertThat(creato.stato()).isEqualTo(StatoHackathon.IN_ISCRIZIONE);
        assertThat(creato.premio()).isEqualByComparingTo("1000");
    }

    @Test
    void soloLOrganizzatorePuoCreare() {
        esisteUtente(ID_GIUDICE, ClasseUtente.REGISTRATO);

        assertThatThrownBy(() -> creazione.creaHackathon(ID_GIUDICE, dati(ADESSO.plusDays(5))))
                .isInstanceOf(OperazioneNonConsentitaException.class);
        verify(hackathonDao, never()).inserisci(any());
    }

    @Test
    void loStaffDeveEssereUnUtenteLibero() {
        esisteStaffLibero();
        esisteUtente(ID_MENTORE, ClasseUtente.MEMBRO_DEL_TEAM);

        assertThatThrownBy(() -> creazione.creaHackathon(ID_ORGANIZZATORE, dati(ADESSO.plusDays(5))))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("non può entrare nello staff");
        verify(hackathonDao, never()).inserisci(any());
    }

    @Test
    void rifiutaIscrizioniGiaScadute() {
        esisteStaffLibero();

        assertThatThrownBy(() -> creazione.creaHackathon(ID_ORGANIZZATORE, dati(ADESSO.minusMinutes(1))))
                .isInstanceOf(DatiNonValidiException.class)
                .hasMessageContaining("nel futuro");
        verify(hackathonDao, never()).inserisci(any());
    }

    @Test
    void datiIncoerentiNonVengonoSalvati() {
        esisteStaffLibero();
        DatiNuovoHackathon incoerenti = new DatiNuovoHackathon(" ", null, ADESSO.plusDays(5),
                ADESSO.plusDays(12), ADESSO.plusDays(10), null, null, 0,
                ID_GIUDICE + "@test.it", List.of());

        assertThatThrownBy(() -> creazione.creaHackathon(ID_ORGANIZZATORE, incoerenti))
                .isInstanceOf(DatiNonValidiException.class)
                .hasMessageContaining("'nome' è obbligatorio")
                .hasMessageContaining("la data di inizio deve precedere la data di fine")
                .hasMessageContaining("premio in denaro è obbligatorio")
                .hasMessageContaining("serve almeno un Mentore");
        verify(hackathonDao, never()).inserisci(any());
    }

    // ---------------------------------------------------------------- Avanza stato

    @Test
    void lOrganizzatoreFaPartireLHackathonDopoLeIscrizioni() {
        esisteUtente(ID_ORGANIZZATORE, ClasseUtente.ORGANIZZATORE);
        esisteHackathon(StatoHackathon.IN_ISCRIZIONE);
        when(hackathonDao.aggiornaStato(ID_HACKATHON, StatoHackathon.IN_ISCRIZIONE, StatoHackathon.IN_CORSO))
                .thenReturn(true);

        assertThat(avanzamento.avanzaStato(ID_ORGANIZZATORE, ID_HACKATHON)).isEqualTo(StatoHackathon.IN_CORSO);

        ArgumentCaptor<EventoHackathon> evento = ArgumentCaptor.forClass(EventoHackathon.class);
        verify(notificatore).notifica(evento.capture());
        assertThat(evento.getValue().tipo()).isEqualTo(EventoHackathon.Tipo.CAMBIO_STATO);
        assertThat(evento.getValue().stato()).isEqualTo(StatoHackathon.IN_CORSO);
    }

    @Test
    void laValutazioneNonApreFinoAllaFineDellHackathon() {
        esisteUtente(ID_ORGANIZZATORE, ClasseUtente.ORGANIZZATORE);
        esisteHackathon(StatoHackathon.IN_CORSO);

        assertThatThrownBy(() -> avanzamento.avanzaStato(ID_ORGANIZZATORE, ID_HACKATHON))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("prima della fine");
        verify(hackathonDao, never()).aggiornaStato(anyInt(), any(), any());
        verify(notificatore, never()).notifica(any());
    }

    @Test
    void unAltroOrganizzatoreNonPuoAvanzare() {
        esisteUtente(ID_ALTRO_MENTORE, ClasseUtente.ORGANIZZATORE);
        esisteHackathon(StatoHackathon.IN_ISCRIZIONE);

        assertThatThrownBy(() -> avanzamento.avanzaStato(ID_ALTRO_MENTORE, ID_HACKATHON))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("che hai creato");
    }

    @Test
    void unCambioDiStatoContemporaneoVieneSegnalato() {
        esisteUtente(ID_ORGANIZZATORE, ClasseUtente.ORGANIZZATORE);
        esisteHackathon(StatoHackathon.IN_ISCRIZIONE);
        when(hackathonDao.aggiornaStato(anyInt(), any(), any())).thenReturn(false);

        assertThatThrownBy(() -> avanzamento.avanzaStato(ID_ORGANIZZATORE, ID_HACKATHON))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("nel frattempo");
    }

    // ---------------------------------------------------------------- Aggiungi mentore

    @Test
    void siAggiungeUnMentoreAncheDopoLaCreazione() {
        esisteUtente(ID_ORGANIZZATORE, ClasseUtente.ORGANIZZATORE);
        esisteUtente(ID_ALTRO_MENTORE, ClasseUtente.REGISTRATO);
        esisteHackathon(StatoHackathon.IN_CORSO);

        UtenteInfoPubblicheRecord mentore = staff.aggiungiMentore(ID_ORGANIZZATORE, ID_HACKATHON, ID_ALTRO_MENTORE + "@test.it");

        assertThat(mentore.classe()).isEqualTo(ClasseUtente.MENTORE);
        verify(moderatoreDao).inserisci(ID_ALTRO_MENTORE, ID_HACKATHON);
        verify(utenteDao).aggiornaClasse(ID_ALTRO_MENTORE, ClasseUtente.MENTORE);
    }

    @Test
    void nonSiAggiungonoMentoriAUnHackathonConcluso() {
        esisteUtente(ID_ORGANIZZATORE, ClasseUtente.ORGANIZZATORE);
        esisteUtente(ID_ALTRO_MENTORE, ClasseUtente.REGISTRATO);
        esisteHackathon(StatoHackathon.CONCLUSO);

        assertThatThrownBy(() -> staff.aggiungiMentore(ID_ORGANIZZATORE, ID_HACKATHON, ID_ALTRO_MENTORE + "@test.it"))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("concluso");
        verify(moderatoreDao, never()).inserisci(anyInt(), anyInt());
    }
}
