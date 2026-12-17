package it.hackathonARA.utenteVisitatore.uVControl;

import it.hackathonARA.condiviso.ClasseUtente;
import it.hackathonARA.condiviso.ValidazioneInput;
import it.hackathonARA.condiviso.eccezioni.CredenzialiNonValideException;
import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteInfoPubblicheRecord;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteRecord;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test di registrazione, accesso e validazione dell'input del Visitatore.
 */
class LogicaVisitatoreTest {

    private final UtenteDao utenteDao = mock(UtenteDao.class);
    private final LogicaRegistrazione registrazione = new LogicaRegistrazione(utenteDao);
    private final LogicaAccesso accesso = new LogicaAccesso(utenteDao);

    @Test
    void laRegistrazioneUsaLIdGeneratoDalDatabaseELaClasseRegistrato() {
        when(utenteDao.esisteMail("mario@test.it")).thenReturn(false);
        when(utenteDao.inserisci(ClasseUtente.REGISTRATO, "Mario", "mario99", "mario@test.it", "password1"))
                .thenReturn(100004);

        UtenteInfoPubblicheRecord utente = registrazione.registra("Mario", "mario99", "mario@test.it", "password1");

        assertThat(utente.id()).isEqualTo(100004);
        assertThat(utente.classe()).isEqualTo(ClasseUtente.REGISTRATO);
    }

    @Test
    void laRegistrazioneConMailGiaUsataVieneRifiutata() {
        when(utenteDao.esisteMail("mario@test.it")).thenReturn(true);

        assertThatThrownBy(() -> registrazione.registra("Mario", "mario99", "mario@test.it", "password1"))
                .isInstanceOf(OperazioneNonConsentitaException.class);
        verify(utenteDao, never()).inserisci(any(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void laRegistrazioneContemporaneaConStessaMailVieneRifiutata() {
        when(utenteDao.esisteMail("mario@test.it")).thenReturn(false);
        when(utenteDao.inserisci(any(), anyString(), anyString(), anyString(), anyString()))
                .thenThrow(new DuplicateKeyException("utente_mail_key"));

        assertThatThrownBy(() -> registrazione.registra("Mario", "mario99", "mario@test.it", "password1"))
                .isInstanceOf(OperazioneNonConsentitaException.class);
    }

    @Test
    void lAccessoConCredenzialiCorretteRestituisceIDatiSenzaPassword() {
        when(utenteDao.trovaPerMail("mario@test.it")).thenReturn(Optional.of(
                new UtenteRecord(7, ClasseUtente.REGISTRATO, "Mario", "mario99", "mario@test.it", "password1")));

        UtenteInfoPubblicheRecord utente = accesso.accedi("mario@test.it", "password1");

        assertThat(utente).isEqualTo(new UtenteInfoPubblicheRecord(7, ClasseUtente.REGISTRATO, "mario99", "mario@test.it"));
    }

    @Test
    void passwordErrataEMailInesistenteDannoLoStessoErrore() {
        when(utenteDao.trovaPerMail("mario@test.it")).thenReturn(Optional.of(
                new UtenteRecord(7, ClasseUtente.REGISTRATO, "Mario", "mario99", "mario@test.it", "password1")));
        when(utenteDao.trovaPerMail("nessuno@test.it")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accesso.accedi("mario@test.it", "sbagliata"))
                .isInstanceOf(CredenzialiNonValideException.class)
                .hasMessage("Mail o password non corrette.");
        assertThatThrownBy(() -> accesso.accedi("nessuno@test.it", "password1"))
                .isInstanceOf(CredenzialiNonValideException.class)
                .hasMessage("Mail o password non corrette.");
    }

    @Test
    void laMailVieneNormalizzataEValidata() {
        assertThat(ValidazioneInput.richiediMail("  Mario@Test.IT ")).isEqualTo("mario@test.it");
        assertThatThrownBy(() -> ValidazioneInput.richiediMail("mario.test.it"))
                .isInstanceOf(DatiNonValidiException.class);
        assertThatThrownBy(() -> ValidazioneInput.richiediNuovaPassword("corta"))
                .isInstanceOf(DatiNonValidiException.class);
    }

    @Test
    void ilToStringDellUtenteNonMostraLaPassword() {
        UtenteRecord utente = new UtenteRecord(7, ClasseUtente.REGISTRATO, "Mario", "mario99", "mario@test.it", "segreta123");

        assertThat(utente.toString()).doesNotContain("segreta123");
    }
}
