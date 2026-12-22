package it.hackathonARA.utenteVisitatore.uVBoundary;

import it.hackathonARA.condiviso.ValidazioneInput;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.condiviso.eccezioni.CredenzialiNonValideException;
import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteInfoPubblicheRecord;
import it.hackathonARA.utenteVisitatore.uVControl.LogicaAccesso;
import it.hackathonARA.utenteVisitatore.uVControl.LogicaConsultazioneHackathon;
import it.hackathonARA.utenteVisitatore.uVControl.LogicaRegistrazione;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Punto di ingresso delle operazioni del Visitatore (utente non autenticato).
 * <p>
 * La Boundary controlla il formato dei dati ricevuti e poi delega ai Control.
 * Le richieste HTTP arrivano da {@link UtenteVisitatoreController}, chiamato dalla CLI.
 *
 * @bce Boundary
 */
@Component
public class UtenteVisitatoreBoundary {

    private final LogicaRegistrazione logicaRegistrazione;
    private final LogicaAccesso logicaAccesso;
    private final LogicaConsultazioneHackathon logicaConsultazione;

    /**
     * Crea la Boundary. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param logicaRegistrazione logica di registrazione
     * @param logicaAccesso       logica di accesso
     * @param logicaConsultazione logica di consultazione pubblica degli hackathon
     */
    public UtenteVisitatoreBoundary(LogicaRegistrazione logicaRegistrazione, LogicaAccesso logicaAccesso,
                                    LogicaConsultazioneHackathon logicaConsultazione) {
        this.logicaRegistrazione = logicaRegistrazione;
        this.logicaAccesso = logicaAccesso;
        this.logicaConsultazione = logicaConsultazione;
    }

    /**
     * Registra un nuovo utente.
     *
     * @principale UC Registrazione.
     * @param nome         nome reale, massimo 100 caratteri
     * @param nomePubblico nome mostrato agli altri utenti, massimo 100 caratteri
     * @param mail         mail per l'accesso; maiuscole e spazi vengono normalizzati
     * @param password     password di almeno 8 caratteri
     * @return le informazioni pubbliche del nuovo utente, compreso l'id
     * @throws DatiNonValidiException           se un campo è vuoto o non ha un formato valido
     * @throws OperazioneNonConsentitaException se la mail è già registrata
     */
    public UtenteInfoPubblicheRecord registrati(String nome, String nomePubblico, String mail, String password) {
        return logicaRegistrazione.registra(
                ValidazioneInput.richiediTesto(nome, "nome", ValidazioneInput.LUNGHEZZA_NOME),
                ValidazioneInput.richiediTesto(nomePubblico, "nome pubblico", ValidazioneInput.LUNGHEZZA_NOME),
                ValidazioneInput.richiediMail(mail),
                ValidazioneInput.richiediNuovaPassword(password));
    }

    /**
     * Esegue l'accesso con mail e password.
     *
     * @principale UC Accesso.
     * @param mail     mail dell'account
     * @param password password dell'account
     * @return le informazioni pubbliche dell'utente autenticato
     * @throws DatiNonValidiException        se un campo è vuoto o la mail non ha un formato valido
     * @throws CredenzialiNonValideException se mail o password non sono corrette
     */
    public UtenteInfoPubblicheRecord accedi(String mail, String password) {
        return logicaAccesso.accedi(
                ValidazioneInput.richiediMail(mail),
                ValidazioneInput.richiediPassword(password));
    }

    /**
     * Elenca tutti gli hackathon con le informazioni pubbliche.
     *
     * @principale UC Consulta hackathon.
     * @return gli hackathon ordinati per data di inizio
     */
    public List<HackathonPubblicoRecord> elencaHackathon() {
        return logicaConsultazione.elencaHackathon();
    }

    /**
     * Mostra le informazioni pubbliche di un hackathon.
     *
     * @principale UC Consulta hackathon.
     * @param idHackathon id dell'hackathon
     * @return le informazioni pubbliche dell'hackathon
     * @throws DatiNonValidiException     se l'id non è positivo
     * @throws RisorsaNonTrovataException se l'hackathon non esiste
     */
    public HackathonPubblicoRecord visualizzaHackathon(int idHackathon) {
        return logicaConsultazione.visualizzaHackathon(ValidazioneInput.richiediId(idHackathon, "id hackathon"));
    }
}
