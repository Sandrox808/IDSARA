package it.hackathonARA.mentore.mEControl;

import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.hackathon.hControl.FaseHackathon;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.mentore.mEEntity.SegnalazioneDao;
import it.hackathonARA.team.tEntity.IscrizioneDao;
import it.hackathonARA.team.tEntity.TeamDao;
import it.hackathonARA.team.tEntity.TeamRecord;
import it.hackathonARA.utenteRegistrato.uREntity.NotificaDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Segnalazione di un team all'Organizzatore da parte di un Mentore, per esempio per
 * una violazione del regolamento.
 *
 * @bce Control
 */
@Service
public class LogicaSegnalazione {

    private final VerificaRuolo verificaRuolo;
    private final HackathonDao hackathonDao;
    private final IscrizioneDao iscrizioneDao;
    private final TeamDao teamDao;
    private final SegnalazioneDao segnalazioneDao;
    private final NotificaDao notificaDao;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo   controlli sul ruolo dell'utente
     * @param hackathonDao    accesso alla tabella {@code hackathon}
     * @param iscrizioneDao   accesso alla tabella {@code iscrizione}
     * @param teamDao         accesso alla tabella {@code team}
     * @param segnalazioneDao accesso alla tabella {@code segnalazione}
     * @param notificaDao     accesso alla tabella {@code notifica}
     */
    public LogicaSegnalazione(VerificaRuolo verificaRuolo, HackathonDao hackathonDao, IscrizioneDao iscrizioneDao,
                              TeamDao teamDao, SegnalazioneDao segnalazioneDao, NotificaDao notificaDao) {
        this.verificaRuolo = verificaRuolo;
        this.hackathonDao = hackathonDao;
        this.iscrizioneDao = iscrizioneDao;
        this.teamDao = teamDao;
        this.segnalazioneDao = segnalazioneDao;
        this.notificaDao = notificaDao;
    }

    /**
     * Segnala all'Organizzatore un team iscritto all'hackathon del Mentore.
     * L'Organizzatore riceve una notifica.
     *
     * @principale UC Segnala team.
     * @param idMentore   id dell'utente autenticato, Mentore dell'hackathon
     * @param idHackathon id dell'hackathon
     * @param idTeam      id del team segnalato
     * @param descrizione motivo della segnalazione, già controllato dalla Boundary
     * @return l'id della segnalazione
     * @throws RisorsaNonTrovataException       se l'hackathon non esiste o il team non è iscritto
     * @throws OperazioneNonConsentitaException se l'utente non è un Mentore dell'hackathon
     *                                          o l'hackathon è concluso
     */
    @Transactional
    public int segnalaTeam(int idMentore, int idHackathon, int idTeam, String descrizione) {
        verificaRuolo.richiediMentoreDelHackathon(idMentore, idHackathon);
        HackathonPubblicoRecord hackathon = hackathonDao.trovaPerId(idHackathon)
                .orElseThrow(() -> new RisorsaNonTrovataException("Hackathon non trovato."));
        FaseHackathon.di(hackathon.stato()).verificaSegnalazione();
        if (!iscrizioneDao.esiste(idTeam, idHackathon)) {
            throw new RisorsaNonTrovataException("Il team non è iscritto a questo hackathon.");
        }
        String nomeTeam = teamDao.trovaPerId(idTeam).map(TeamRecord::nome).orElse("#" + idTeam);

        int idSegnalazione = segnalazioneDao.inserisci(idMentore, idTeam, idHackathon, descrizione);
        hackathonDao.trovaOrganizzatore(idHackathon).ifPresent(idOrganizzatore ->
                notificaDao.notificaUtente(idOrganizzatore, idHackathon,
                        "Nuova segnalazione sul team \"" + nomeTeam + "\" nell'hackathon \""
                                + hackathon.nome() + "\": " + descrizione));
        return idSegnalazione;
    }
}
