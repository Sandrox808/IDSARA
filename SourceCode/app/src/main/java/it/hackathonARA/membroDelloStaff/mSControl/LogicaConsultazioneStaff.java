package it.hackathonARA.membroDelloStaff.mSControl;

import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.sottomissione.sEntity.SottomissioneDao;
import it.hackathonARA.sottomissione.sEntity.SottomissioneRecord;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Consultazioni comuni a tutto lo staff: Organizzatore, Giudice e Mentore.
 * <p>
 * La traccia consente allo staff di vedere l'elenco di tutti gli hackathon (come il
 * Visitatore) e le sottomissioni dei team, ma <b>solo</b> per gli hackathon a cui è assegnato.
 *
 * @bce Control
 */
@Service
public class LogicaConsultazioneStaff {

    private final VerificaRuolo verificaRuolo;
    private final HackathonDao hackathonDao;
    private final SottomissioneDao sottomissioneDao;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo    controlli sul ruolo dell'utente
     * @param hackathonDao     accesso alla tabella {@code hackathon}
     * @param sottomissioneDao accesso alla tabella {@code sottomissione}
     */
    public LogicaConsultazioneStaff(VerificaRuolo verificaRuolo, HackathonDao hackathonDao,
                                    SottomissioneDao sottomissioneDao) {
        this.verificaRuolo = verificaRuolo;
        this.hackathonDao = hackathonDao;
        this.sottomissioneDao = sottomissioneDao;
    }

    /**
     * Elenca gli hackathon a cui il membro dello staff è assegnato.
     *
     * @principale UC Visualizza hackathon assegnati.
     * @param idUtente id dell'utente autenticato, membro dello staff
     * @return gli hackathon assegnati, ordinati per data di inizio
     * @throws RisorsaNonTrovataException       se l'utente non esiste
     * @throws OperazioneNonConsentitaException se l'utente non fa parte dello staff
     */
    public List<HackathonPubblicoRecord> visualizzaHackathonAssegnati(int idUtente) {
        verificaRuolo.richiediStaff(idUtente);
        return hackathonDao.elencaPerStaff(idUtente);
    }

    /**
     * Elenca le sottomissioni dei team per un hackathon a cui il membro dello staff è assegnato.
     *
     * @principale UC Visualizza sottomissioni.
     * @param idUtente    id dell'utente autenticato, membro dello staff
     * @param idHackathon id dell'hackathon
     * @return le sottomissioni con voto e giudizio, se già assegnati
     * @throws RisorsaNonTrovataException       se l'utente o l'hackathon non esistono
     * @throws OperazioneNonConsentitaException se l'utente non è nello staff di quell'hackathon
     */
    public List<SottomissioneRecord> visualizzaSottomissioni(int idUtente, int idHackathon) {
        verificaRuolo.richiediStaffDelHackathon(idUtente, idHackathon);
        return sottomissioneDao.elencaPerHackathon(idHackathon);
    }
}
