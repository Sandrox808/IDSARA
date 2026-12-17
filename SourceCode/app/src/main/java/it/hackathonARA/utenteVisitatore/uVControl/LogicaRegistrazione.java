package it.hackathonARA.utenteVisitatore.uVControl;

import it.hackathonARA.condiviso.ClasseUtente;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteInfoPubblicheRecord;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

/**
 * Logica di registrazione: trasforma un Visitatore in Utente Registrato.
 * <p>
 * Il nuovo utente riceve la classe {@link ClasseUtente#REGISTRATO}; l'id viene
 * generato dal database. I dati arrivano già validati dalla Boundary.
 *
 * @bce Control
 */
@Service
public class LogicaRegistrazione {

    private final UtenteDao utenteDao;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param utenteDao accesso alla tabella {@code utente}
     */
    public LogicaRegistrazione(UtenteDao utenteDao) {
        this.utenteDao = utenteDao;
    }

    /**
     * Registra un nuovo utente sulla piattaforma.
     *
     * @principale UC Registrazione.
     * @param nome         nome reale dell'utente
     * @param nomePubblico nome mostrato agli altri utenti
     * @param mail         mail già normalizzata in minuscolo, usata per l'accesso
     * @param password     password scelta dall'utente
     * @return le informazioni pubbliche del nuovo utente, compreso l'id generato
     * @throws OperazioneNonConsentitaException se la mail è già usata da un altro account
     */
    public UtenteInfoPubblicheRecord registra(String nome, String nomePubblico, String mail, String password) {
        if (utenteDao.esisteMail(mail)) {
            throw mailGiaUsata();
        }
        try {
            int id = utenteDao.inserisci(ClasseUtente.REGISTRATO, nome, nomePubblico, mail, password);
            return new UtenteInfoPubblicheRecord(id, ClasseUtente.REGISTRATO, nomePubblico, mail);
        } catch (DuplicateKeyException e) {
            // Due registrazioni contemporanee con la stessa mail: il controllo sopra le lascia
            // passare entrambe, ma il vincolo UNIQUE del database blocca la seconda.
            throw mailGiaUsata();
        }
    }

    /**
     * Crea l'eccezione per la mail già registrata, usata in due punti di {@link #registra}.
     *
     * @supporto Costruzione del messaggio di errore.
     * @return l'eccezione da lanciare
     */
    private OperazioneNonConsentitaException mailGiaUsata() {
        return new OperazioneNonConsentitaException("La mail è già usata da un altro account.");
    }
}
