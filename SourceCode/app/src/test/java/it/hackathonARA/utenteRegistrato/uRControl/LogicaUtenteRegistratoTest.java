package it.hackathonARA.utenteRegistrato.uRControl;

import it.hackathonARA.condiviso.ClasseUtente;
import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.team.tEntity.IscrizioneDao;
import it.hackathonARA.team.tEntity.TeamDao;
import it.hackathonARA.team.tEntity.TeamRecord;
import it.hackathonARA.utenteRegistrato.uREntity.InvitoDao;
import it.hackathonARA.utenteRegistrato.uREntity.InvitoRecord;
import it.hackathonARA.utenteRegistrato.uREntity.StatoInvito;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteRecord;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.OptionalInt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test di creazione dei team e gestione degli inviti.
 * I DAO sono simulati con Mockito; {@link VerificaRuolo} è quello reale.
 */
class LogicaUtenteRegistratoTest {

    private static final int ID_LIBERO = 1;
    private static final int ID_MEMBRO = 2;
    private static final int ID_TEAM = 50;

    private final UtenteDao utenteDao = mock(UtenteDao.class);
    private final TeamDao teamDao = mock(TeamDao.class);
    private final InvitoDao invitoDao = mock(InvitoDao.class);
    private final IscrizioneDao iscrizioneDao = mock(IscrizioneDao.class);
    private final VerificaRuolo verificaRuolo = new VerificaRuolo(utenteDao, teamDao, mock(HackathonDao.class));

    private final LogicaTeam logicaTeam = new LogicaTeam(verificaRuolo, teamDao, utenteDao, invitoDao);
    private final LogicaInviti logicaInviti =
            new LogicaInviti(verificaRuolo, utenteDao, teamDao, invitoDao, iscrizioneDao);

    private void esisteUtente(int id, ClasseUtente classe, String mail) {
        UtenteRecord utente = new UtenteRecord(id, classe, "Nome" + id, "pubblico" + id, mail, "password1");
        when(utenteDao.trovaPerId(id)).thenReturn(Optional.of(utente));
        when(utenteDao.trovaPerMail(mail)).thenReturn(Optional.of(utente));
    }

    private void esisteMembro(int id, String mail) {
        esisteUtente(id, ClasseUtente.MEMBRO_DEL_TEAM, mail);
        when(teamDao.trovaIdTeamDiUtente(id)).thenReturn(Optional.of(ID_TEAM));
    }

    private InvitoRecord invito(int id, int destinatario, StatoInvito stato) {
        return new InvitoRecord(id, ID_TEAM, "Alfa", ID_MEMBRO, "pubblico2", destinatario, stato, OffsetDateTime.now());
    }

    // ---------------------------------------------------------------- Crea team

    @Test
    void creaTeamRendeLUtenteMembroEAnnullaIsuoiInviti() {
        esisteUtente(ID_LIBERO, ClasseUtente.REGISTRATO, "libero@test.it");
        when(teamDao.esisteNome("Alfa")).thenReturn(false);
        when(teamDao.inserisci("Alfa")).thenReturn(ID_TEAM);

        TeamRecord team = logicaTeam.creaTeam(ID_LIBERO, "Alfa");

        assertThat(team).isEqualTo(new TeamRecord(ID_TEAM, "Alfa"));
        verify(teamDao).aggiungiMembro(ID_TEAM, ID_LIBERO);
        verify(utenteDao).aggiornaClasse(ID_LIBERO, ClasseUtente.MEMBRO_DEL_TEAM);
        verify(invitoDao).annullaInAttesaPerDestinatario(ID_LIBERO);
    }

    @Test
    void unMembroDelTeamNonPuoCreareUnAltroTeam() {
        esisteMembro(ID_MEMBRO, "membro@test.it");

        assertThatThrownBy(() -> logicaTeam.creaTeam(ID_MEMBRO, "Beta"))
                .isInstanceOf(OperazioneNonConsentitaException.class);
        verify(teamDao, never()).inserisci(anyString());
    }

    @Test
    void ilNomeDelTeamDeveEssereUnico() {
        esisteUtente(ID_LIBERO, ClasseUtente.REGISTRATO, "libero@test.it");
        when(teamDao.esisteNome("Alfa")).thenReturn(true);

        assertThatThrownBy(() -> logicaTeam.creaTeam(ID_LIBERO, "Alfa"))
                .isInstanceOf(OperazioneNonConsentitaException.class);
    }

    // ---------------------------------------------------------------- Invita utente

    @Test
    void unMembroInvitaUnUtenteLibero() {
        esisteMembro(ID_MEMBRO, "membro@test.it");
        esisteUtente(ID_LIBERO, ClasseUtente.REGISTRATO, "libero@test.it");
        when(iscrizioneDao.limiteDimensioneTeam(ID_TEAM)).thenReturn(OptionalInt.empty());
        when(invitoDao.inserisci(ID_TEAM, ID_MEMBRO, ID_LIBERO)).thenReturn(900);

        assertThat(logicaInviti.invitaUtente(ID_MEMBRO, "libero@test.it")).isEqualTo(900);
    }

    @Test
    void unUtenteSenzaTeamNonPuoInvitare() {
        esisteUtente(ID_LIBERO, ClasseUtente.REGISTRATO, "libero@test.it");

        assertThatThrownBy(() -> logicaInviti.invitaUtente(ID_LIBERO, "altro@test.it"))
                .isInstanceOf(OperazioneNonConsentitaException.class);
    }

    @Test
    void nonSiInvitaChiEGiaInUnTeam() {
        esisteMembro(ID_MEMBRO, "membro@test.it");
        esisteUtente(3, ClasseUtente.MEMBRO_DEL_TEAM, "occupato@test.it");

        assertThatThrownBy(() -> logicaInviti.invitaUtente(ID_MEMBRO, "occupato@test.it"))
                .isInstanceOf(OperazioneNonConsentitaException.class);
    }

    @Test
    void nonSiInvitaSeIlTeamEAlCompleto() {
        esisteMembro(ID_MEMBRO, "membro@test.it");
        esisteUtente(ID_LIBERO, ClasseUtente.REGISTRATO, "libero@test.it");
        when(iscrizioneDao.limiteDimensioneTeam(ID_TEAM)).thenReturn(OptionalInt.of(4));
        when(teamDao.contaMembri(ID_TEAM)).thenReturn(4);

        assertThatThrownBy(() -> logicaInviti.invitaUtente(ID_MEMBRO, "libero@test.it"))
                .isInstanceOf(OperazioneNonConsentitaException.class)
                .hasMessageContaining("dimensione massima");
        verify(invitoDao, never()).inserisci(anyInt(), anyInt(), anyInt());
    }

    // ---------------------------------------------------------------- Accetta / rifiuta invito

    @Test
    void accettareUnInvitoFaEntrareNelTeam() {
        esisteUtente(ID_LIBERO, ClasseUtente.REGISTRATO, "libero@test.it");
        when(invitoDao.trovaPerId(900)).thenReturn(Optional.of(invito(900, ID_LIBERO, StatoInvito.IN_ATTESA)));
        when(iscrizioneDao.limiteDimensioneTeam(ID_TEAM)).thenReturn(OptionalInt.empty());

        TeamRecord team = logicaInviti.accettaInvito(ID_LIBERO, 900);

        assertThat(team).isEqualTo(new TeamRecord(ID_TEAM, "Alfa"));
        verify(teamDao).aggiungiMembro(ID_TEAM, ID_LIBERO);
        verify(utenteDao).aggiornaClasse(ID_LIBERO, ClasseUtente.MEMBRO_DEL_TEAM);
        verify(invitoDao).aggiornaStato(900, StatoInvito.ACCETTATO);
        verify(invitoDao).annullaInAttesaPerDestinatario(ID_LIBERO);
    }

    @Test
    void nonSiAccettaLInvitoDiUnAltroUtente() {
        esisteUtente(ID_LIBERO, ClasseUtente.REGISTRATO, "libero@test.it");
        when(invitoDao.trovaPerId(900)).thenReturn(Optional.of(invito(900, 99, StatoInvito.IN_ATTESA)));

        assertThatThrownBy(() -> logicaInviti.accettaInvito(ID_LIBERO, 900))
                .isInstanceOf(RisorsaNonTrovataException.class);
    }

    @Test
    void nonSiAccettaUnInvitoGiaRifiutato() {
        esisteUtente(ID_LIBERO, ClasseUtente.REGISTRATO, "libero@test.it");
        when(invitoDao.trovaPerId(900)).thenReturn(Optional.of(invito(900, ID_LIBERO, StatoInvito.RIFIUTATO)));

        assertThatThrownBy(() -> logicaInviti.accettaInvito(ID_LIBERO, 900))
                .isInstanceOf(OperazioneNonConsentitaException.class);
    }

    @Test
    void rifiutareUnInvitoNeCambiaLoStato() {
        when(invitoDao.trovaPerId(900)).thenReturn(Optional.of(invito(900, ID_LIBERO, StatoInvito.IN_ATTESA)));

        logicaInviti.rifiutaInvito(ID_LIBERO, 900);

        verify(invitoDao).aggiornaStato(900, StatoInvito.RIFIUTATO);
    }
}
