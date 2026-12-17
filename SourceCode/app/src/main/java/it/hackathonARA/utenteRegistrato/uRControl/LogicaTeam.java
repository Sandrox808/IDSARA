package it.hackathonARA.utenteRegistrato.uRControl;

import it.hackathonARA.condiviso.ClasseUtente;
import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.team.tEntity.TeamDao;
import it.hackathonARA.team.tEntity.TeamRecord;
import it.hackathonARA.utenteRegistrato.uREntity.InvitoDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteDao;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creazione di un team da parte di un Utente Registrato.
 * <p>
 * Chi crea il team ne diventa il primo membro e passa dalla classe
 * {@link ClasseUtente#REGISTRATO} a {@link ClasseUtente#MEMBRO_DEL_TEAM}.
 *
 * @bce Control
 */
@Service
public class LogicaTeam {

    private final VerificaRuolo verificaRuolo;
    private final TeamDao teamDao;
    private final UtenteDao utenteDao;
    private final InvitoDao invitoDao;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo controlli sul ruolo dell'utente
     * @param teamDao       accesso alle tabelle {@code team} e {@code membri_team}
     * @param utenteDao     accesso alla tabella {@code utente}
     * @param invitoDao     accesso alla tabella {@code invito}
     */
    public LogicaTeam(VerificaRuolo verificaRuolo, TeamDao teamDao, UtenteDao utenteDao, InvitoDao invitoDao) {
        this.verificaRuolo = verificaRuolo;
        this.teamDao = teamDao;
        this.utenteDao = utenteDao;
        this.invitoDao = invitoDao;
    }

    /**
     * Crea un nuovo team con l'utente come primo membro.
     * <p>
     * Le scritture (team, membro, classe, inviti) avvengono in un'unica transazione:
     * se una fallisce, il database torna allo stato precedente.
     *
     * @principale UC Crea team.
     * @param idUtente id dell'utente autenticato
     * @param nomeTeam nome del nuovo team
     * @return il team creato
     * @throws RisorsaNonTrovataException       se l'utente non esiste
     * @throws OperazioneNonConsentitaException se l'utente fa già parte di un team, è un membro
     *                                          dello staff, oppure il nome è già usato
     */
    @Transactional
    public TeamRecord creaTeam(int idUtente, String nomeTeam) {
        verificaRuolo.richiediClasse(idUtente, ClasseUtente.REGISTRATO,
                "Solo un utente registrato che non fa parte di un team può creare un team.");
        if (teamDao.esisteNome(nomeTeam)) {
            throw new OperazioneNonConsentitaException("Esiste già un team con il nome '" + nomeTeam + "'.");
        }
        try {
            int idTeam = teamDao.inserisci(nomeTeam);
            teamDao.aggiungiMembro(idTeam, idUtente);
            utenteDao.aggiornaClasse(idUtente, ClasseUtente.MEMBRO_DEL_TEAM);
            // Da questo momento l'utente è in un team: gli inviti che aveva ricevuto non valgono più.
            invitoDao.annullaInAttesaPerDestinatario(idUtente);
            return new TeamRecord(idTeam, nomeTeam);
        } catch (DuplicateKeyException e) {
            // Richiesta contemporanea: un altro team con lo stesso nome, o lo stesso utente in un altro team.
            throw new OperazioneNonConsentitaException(
                    "Impossibile creare il team: il nome è già usato oppure fai già parte di un team.");
        }
    }
}
