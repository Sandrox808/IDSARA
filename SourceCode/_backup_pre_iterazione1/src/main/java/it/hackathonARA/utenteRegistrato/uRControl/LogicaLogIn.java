package it.hackathonARA.utenteRegistrato.uRControl;

import it.hackathonARA.utenteRegistrato.uREntity.uRInformazioniPubblicheRecord;
import it.hackathonARA.utenteRegistrato.uREntity.utenteRegistratoRecord;
import org.springframework.stereotype.Service;


/**
 * Logica di Accesso per un UtenteVisitatore
 * */
@Service
public class LogicaLogIn {
    private final utenteRegistrato dao;

    public LogicaLogIn(utenteRegistrato utente){this.dao = utente;}

    public uRInformazioniPubblicheRecord accedi(String mail, String password) {
        if(!dao.controlloSuMail(mail)){throw new RuntimeException("Nessun Account collegato alla mail.");}

        return dao.fornisciDati(mail, password);
    }
}
