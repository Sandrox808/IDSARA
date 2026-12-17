package it.hackathonARA.utenteVisitatore.uVControl;

import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Consultazione delle informazioni pubbliche degli hackathon.
 * <p>
 * Non richiede autenticazione: la usa il Visitatore e, per ereditarietà delle
 * responsabilità, anche l'Utente Registrato e il Membro del Team.
 *
 * @bce Control
 */
@Service
public class LogicaConsultazioneHackathon {

    private final HackathonDao hackathonDao;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param hackathonDao accesso alla tabella {@code hackathon}
     */
    public LogicaConsultazioneHackathon(HackathonDao hackathonDao) {
        this.hackathonDao = hackathonDao;
    }

    /**
     * Elenca tutti gli hackathon del sistema con le loro informazioni pubbliche.
     *
     * @principale UC Consulta hackathon.
     * @return gli hackathon ordinati per data di inizio, lista vuota se non ce ne sono
     */
    public List<HackathonPubblicoRecord> elencaHackathon() {
        return hackathonDao.elencaTutti();
    }

    /**
     * Restituisce le informazioni pubbliche di un hackathon.
     *
     * @principale UC Consulta hackathon.
     * @param idHackathon id dell'hackathon
     * @return le informazioni pubbliche dell'hackathon
     * @throws RisorsaNonTrovataException se l'hackathon non esiste
     */
    public HackathonPubblicoRecord visualizzaHackathon(int idHackathon) {
        return hackathonDao.trovaPerId(idHackathon)
                .orElseThrow(() -> new RisorsaNonTrovataException("Hackathon non trovato."));
    }
}
