package it.hackathonARA.organizzatore.oRControl;

import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.mentore.mEEntity.SegnalazioneDao;
import it.hackathonARA.mentore.mEEntity.SegnalazioneRecord;
import it.hackathonARA.utenteRegistrato.uREntity.NotificaDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Gestione, da parte dell'Organizzatore, delle segnalazioni inviate dai Mentori.
 *
 * @bce Control
 */
@Service
public class LogicaSegnalazioni {

    private final VerificaRuolo verificaRuolo;
    private final SegnalazioneDao segnalazioneDao;
    private final NotificaDao notificaDao;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo   controlli sul ruolo dell'utente
     * @param segnalazioneDao accesso alla tabella {@code segnalazione}
     * @param notificaDao     accesso alla tabella {@code notifica}
     */
    public LogicaSegnalazioni(VerificaRuolo verificaRuolo, SegnalazioneDao segnalazioneDao, NotificaDao notificaDao) {
        this.verificaRuolo = verificaRuolo;
        this.segnalazioneDao = segnalazioneDao;
        this.notificaDao = notificaDao;
    }

    /**
     * Elenca le segnalazioni ricevute per un hackathon dell'Organizzatore.
     *
     * @principale UC Visualizza segnalazioni.
     * @param idOrganizzatore id dell'utente autenticato, Organizzatore dell'hackathon
     * @param idHackathon     id dell'hackathon
     * @return le segnalazioni, prima le aperte
     * @throws RisorsaNonTrovataException       se l'hackathon non esiste
     * @throws OperazioneNonConsentitaException se l'utente non è l'Organizzatore dell'hackathon
     */
    public List<SegnalazioneRecord> visualizzaSegnalazioni(int idOrganizzatore, int idHackathon) {
        verificaRuolo.richiediOrganizzatoreDelHackathon(idOrganizzatore, idHackathon);
        return segnalazioneDao.elencaPerHackathon(idHackathon);
    }

    /**
     * Segna una segnalazione come gestita. Il Mentore che l'ha inviata riceve una notifica.
     *
     * @principale UC Gestisci segnalazione.
     * @param idOrganizzatore id dell'utente autenticato, Organizzatore dell'hackathon
     * @param idSegnalazione  id della segnalazione
     * @throws RisorsaNonTrovataException       se la segnalazione non esiste
     * @throws OperazioneNonConsentitaException se l'utente non è l'Organizzatore o la segnalazione è già gestita
     */
    @Transactional
    public void gestisciSegnalazione(int idOrganizzatore, int idSegnalazione) {
        SegnalazioneRecord segnalazione = segnalazioneDao.trova(idSegnalazione)
                .orElseThrow(() -> new RisorsaNonTrovataException("Segnalazione non trovata."));
        verificaRuolo.richiediOrganizzatoreDelHackathon(idOrganizzatore, segnalazione.idHackathon());
        if (!segnalazioneDao.segnaGestita(idSegnalazione)) {
            throw new OperazioneNonConsentitaException("Questa segnalazione è già stata gestita.");
        }
        notificaDao.notificaUtente(segnalazione.idMentore(), segnalazione.idHackathon(),
                "La tua segnalazione sul team \"" + segnalazione.nomeTeam() + "\" è stata gestita dall'Organizzatore.");
    }
}
