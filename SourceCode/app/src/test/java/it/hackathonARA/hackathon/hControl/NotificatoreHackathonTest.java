package it.hackathonARA.hackathon.hControl;

import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;
import it.hackathonARA.utenteRegistrato.uREntity.NotificaDao;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * Test del pattern Observer: registrazione, rimozione e notifica degli osservatori,
 * e i due osservatori che scrivono le notifiche.
 */
class NotificatoreHackathonTest {

    private static final HackathonPubblicoRecord HACKATHON = new HackathonPubblicoRecord(7, "HackHub",
            StatoHackathon.IN_ISCRIZIONE, OffsetDateTime.now(), OffsetDateTime.now(), OffsetDateTime.now(),
            null, new BigDecimal("500.00"), 4);

    @Test
    void notificaTuttiGliOsservatoriNellOrdineDiRegistrazione() {
        List<String> ricevuti = new ArrayList<>();
        OsservatoreHackathon primo = evento -> ricevuti.add("primo " + evento.tipo());
        OsservatoreHackathon secondo = evento -> ricevuti.add("secondo " + evento.tipo());
        NotificatoreHackathon notificatore = new NotificatoreHackathon(List.of(primo));
        notificatore.registra(secondo);

        notificatore.notifica(EventoHackathon.cambioStato(HACKATHON, StatoHackathon.IN_CORSO));

        assertThat(ricevuti).containsExactly("primo CAMBIO_STATO", "secondo CAMBIO_STATO");
    }

    @Test
    void unOsservatoreRimossoNonRiceveNienteENonSiRegistraDueVolte() {
        List<String> ricevuti = new ArrayList<>();
        OsservatoreHackathon osservatore = evento -> ricevuti.add("ricevuto");
        NotificatoreHackathon notificatore = new NotificatoreHackathon(List.of());

        notificatore.registra(osservatore);
        notificatore.registra(osservatore);
        assertThat(notificatore.osservatori()).hasSize(1);

        notificatore.rimuovi(osservatore);
        notificatore.notifica(EventoHackathon.cambioStato(HACKATHON, StatoHackathon.IN_CORSO));
        assertThat(ricevuti).isEmpty();
    }

    @Test
    void iPartecipantiRicevonoCambiDiStatoEVincitore() {
        NotificaDao notificaDao = mock(NotificaDao.class);
        NotificaPartecipanti partecipanti = new NotificaPartecipanti(notificaDao);

        partecipanti.aggiorna(EventoHackathon.cambioStato(HACKATHON, StatoHackathon.IN_CORSO));
        partecipanti.aggiorna(EventoHackathon.vincitoreProclamato(HACKATHON, 50, "Alfa"));

        verify(notificaDao).notificaMembriIscritti(eq(7), contains("in corso"));
        verify(notificaDao).notificaMembriIscritti(eq(7), contains("ha vinto il team \"Alfa\""));
    }

    @Test
    void ilVincitoreRiceveSoloLaProclamazione() {
        NotificaDao notificaDao = mock(NotificaDao.class);
        NotificaVincitore vincitore = new NotificaVincitore(notificaDao);

        vincitore.aggiorna(EventoHackathon.cambioStato(HACKATHON, StatoHackathon.IN_VALUTAZIONE));
        verify(notificaDao, never()).notificaMembriTeam(anyInt(), anyInt(), anyString());

        vincitore.aggiorna(EventoHackathon.vincitoreProclamato(HACKATHON, 50, "Alfa"));
        verify(notificaDao).notificaMembriTeam(eq(50), eq(7), contains("500.00 euro"));
    }
}
