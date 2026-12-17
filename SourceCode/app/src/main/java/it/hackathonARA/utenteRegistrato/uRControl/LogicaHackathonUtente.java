package it.hackathonARA.utenteRegistrato.uRControl;

import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonDettaglioRecord;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import org.springframework.stereotype.Service;

/**
 * Consultazione completa di un hackathon, riservata agli utenti registrati.
 * <p>
 * Rispetto al Visitatore, l'utente registrato vede anche regolamento, Giudice,
 * Mentori e team vincitore.
 *
 * @bce Control
 */
@Service
public class LogicaHackathonUtente {

    private final VerificaRuolo verificaRuolo;
    private final HackathonDao hackathonDao;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo controlli sul ruolo dell'utente
     * @param hackathonDao  accesso alla tabella {@code hackathon}
     */
    public LogicaHackathonUtente(VerificaRuolo verificaRuolo, HackathonDao hackathonDao) {
        this.verificaRuolo = verificaRuolo;
        this.hackathonDao = hackathonDao;
    }

    /**
     * Restituisce tutte le informazioni di un hackathon.
     *
     * @principale UC Consulta dettaglio hackathon.
     * @param idUtente    id dell'utente autenticato
     * @param idHackathon id dell'hackathon
     * @return il dettaglio completo dell'hackathon
     * @throws RisorsaNonTrovataException se l'utente o l'hackathon non esistono
     */
    public HackathonDettaglioRecord visualizzaDettaglioHackathon(int idUtente, int idHackathon) {
        verificaRuolo.richiediUtente(idUtente);
        return hackathonDao.trovaDettaglio(idHackathon)
                .orElseThrow(() -> new RisorsaNonTrovataException("Hackathon non trovato."));
    }
}
