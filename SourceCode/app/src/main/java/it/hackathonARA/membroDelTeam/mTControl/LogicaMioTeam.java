package it.hackathonARA.membroDelTeam.mTControl;

import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.team.tEntity.TeamDao;
import it.hackathonARA.team.tEntity.TeamDettaglioRecord;
import it.hackathonARA.team.tEntity.TeamRecord;
import org.springframework.stereotype.Service;

/**
 * Consultazione del proprio team da parte di un Membro del Team.
 *
 * @bce Control
 */
@Service
public class LogicaMioTeam {

    private final VerificaRuolo verificaRuolo;
    private final TeamDao teamDao;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo controlli sul ruolo dell'utente
     * @param teamDao       accesso alle tabelle {@code team} e {@code membri_team}
     */
    public LogicaMioTeam(VerificaRuolo verificaRuolo, TeamDao teamDao) {
        this.verificaRuolo = verificaRuolo;
        this.teamDao = teamDao;
    }

    /**
     * Restituisce il team dell'utente con l'elenco dei membri.
     *
     * @principale UC Visualizza team.
     * @param idUtente id dell'utente autenticato, che deve essere membro di un team
     * @return il team con i suoi membri
     * @throws RisorsaNonTrovataException       se l'utente o il team non esistono
     * @throws OperazioneNonConsentitaException se l'utente non è in un team
     */
    public TeamDettaglioRecord visualizzaMioTeam(int idUtente) {
        int idTeam = verificaRuolo.richiediTeamDelMembro(idUtente);
        TeamRecord team = teamDao.trovaPerId(idTeam)
                .orElseThrow(() -> new RisorsaNonTrovataException("Team non trovato."));
        return new TeamDettaglioRecord(team.id(), team.nome(), teamDao.elencaMembri(idTeam));
    }
}
