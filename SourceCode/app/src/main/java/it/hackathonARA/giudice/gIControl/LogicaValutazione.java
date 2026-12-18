package it.hackathonARA.giudice.gIControl;

import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.hackathon.hControl.FaseHackathon;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.sottomissione.sEntity.SottomissioneDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Valutazione delle sottomissioni da parte del Giudice.
 * <p>
 * La traccia chiede una valutazione composta da un breve giudizio scritto e da un
 * punteggio da 0 a 10, alla conclusione dell'hackathon: la fase (pattern State)
 * consente la valutazione solo quando l'hackathon è in valutazione. Fino alla
 * proclamazione il Giudice può correggere una valutazione già data.
 *
 * @bce Control
 */
@Service
public class LogicaValutazione {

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
    public LogicaValutazione(VerificaRuolo verificaRuolo, HackathonDao hackathonDao,
                             SottomissioneDao sottomissioneDao) {
        this.verificaRuolo = verificaRuolo;
        this.hackathonDao = hackathonDao;
        this.sottomissioneDao = sottomissioneDao;
    }

    /**
     * Assegna voto e giudizio alla sottomissione di un team.
     *
     * @principale UC Valuta sottomissione.
     * @param idGiudice   id dell'utente autenticato, Giudice dell'hackathon
     * @param idHackathon id dell'hackathon
     * @param idTeam      id del team che ha consegnato
     * @param voto        punteggio da 0 a 10, già controllato dalla Boundary
     * @param giudizio    breve giudizio scritto, già controllato dalla Boundary
     * @throws RisorsaNonTrovataException       se l'hackathon non esiste o il team non ha consegnato
     * @throws OperazioneNonConsentitaException se l'utente non è il Giudice dell'hackathon
     *                                          o l'hackathon non è in valutazione
     */
    @Transactional
    public void valutaSottomissione(int idGiudice, int idHackathon, int idTeam, int voto, String giudizio) {
        verificaRuolo.richiediGiudiceDelHackathon(idGiudice, idHackathon);
        HackathonPubblicoRecord hackathon = hackathonDao.trovaPerId(idHackathon)
                .orElseThrow(() -> new RisorsaNonTrovataException("Hackathon non trovato."));
        FaseHackathon.di(hackathon.stato()).verificaValutazione();

        if (sottomissioneDao.valuta(idTeam, idHackathon, voto, giudizio) == 0) {
            throw new RisorsaNonTrovataException("Il team non ha consegnato una sottomissione per questo hackathon.");
        }
    }
}
