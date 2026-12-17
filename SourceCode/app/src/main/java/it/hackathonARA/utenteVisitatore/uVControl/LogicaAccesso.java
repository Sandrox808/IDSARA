package it.hackathonARA.utenteVisitatore.uVControl;

import it.hackathonARA.condiviso.eccezioni.CredenzialiNonValideException;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteInfoPubblicheRecord;
import org.springframework.stereotype.Service;

/**
 * Logica di accesso: verifica le credenziali di un Visitatore e lo identifica come
 * Utente Registrato.
 * <p>
 * Il logout non ha logica lato server: con il token JWT previsto per la CLI, uscire
 * significa che il client cancella il proprio token.
 *
 * @bce Control
 */
@Service
public class LogicaAccesso {

    private final UtenteDao utenteDao;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param utenteDao accesso alla tabella {@code utente}
     */
    public LogicaAccesso(UtenteDao utenteDao) {
        this.utenteDao = utenteDao;
    }

    /**
     * Verifica mail e password e restituisce i dati dell'utente.
     * <p>
     * Se la mail non esiste o la password è sbagliata il messaggio è lo stesso, così
     * non si rivela quali mail sono registrate.
     *
     * @principale UC Accesso.
     * @param mail     mail già normalizzata in minuscolo
     * @param password password inserita
     * @return le informazioni pubbliche dell'utente, senza password
     * @throws CredenzialiNonValideException se mail o password non sono corrette
     */
    public UtenteInfoPubblicheRecord accedi(String mail, String password) {
        return utenteDao.trovaPerMail(mail)
                .filter(utente -> passwordCorrisponde(password, utente.password()))
                .orElseThrow(() -> new CredenzialiNonValideException("Mail o password non corrette."))
                .informazioniPubbliche();
    }

    /**
     * Confronta la password inserita con quella salvata.
     * <p>
     * Oggi le password sono in chiaro. Quando si passerà all'hash (per esempio BCrypt)
     * cambierà solo questo metodo, insieme al salvataggio in registrazione.
     *
     * @supporto Controllo delle credenziali.
     * @param inserita password inserita dall'utente
     * @param salvata  password salvata nel database
     * @return {@code true} se le password corrispondono
     */
    private boolean passwordCorrisponde(String inserita, String salvata) {
        return salvata.equals(inserita);
    }
}
