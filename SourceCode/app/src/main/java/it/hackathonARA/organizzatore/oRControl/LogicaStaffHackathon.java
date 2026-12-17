package it.hackathonARA.organizzatore.oRControl;

import it.hackathonARA.condiviso.ClasseUtente;
import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.hackathon.hControl.FaseHackathon;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.ModeratoreDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteInfoPubblicheRecord;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteRecord;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestione dello staff di un hackathon già creato.
 * <p>
 * Il Giudice e i primi Mentori si scelgono alla creazione ({@link LogicaCreazioneHackathon});
 * qui l'Organizzatore può aggiungere altri Mentori, come prevede la traccia,
 * in qualsiasi fase tranne quella conclusa.
 *
 * @bce Control
 */
@Service
public class LogicaStaffHackathon {

    private final VerificaRuolo verificaRuolo;
    private final HackathonDao hackathonDao;
    private final ModeratoreDao moderatoreDao;
    private final UtenteDao utenteDao;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo controlli sul ruolo dell'utente
     * @param hackathonDao  accesso alla tabella {@code hackathon}
     * @param moderatoreDao accesso alla tabella {@code moderatore}
     * @param utenteDao     accesso alla tabella {@code utente}
     */
    public LogicaStaffHackathon(VerificaRuolo verificaRuolo, HackathonDao hackathonDao,
                                ModeratoreDao moderatoreDao, UtenteDao utenteDao) {
        this.verificaRuolo = verificaRuolo;
        this.hackathonDao = hackathonDao;
        this.moderatoreDao = moderatoreDao;
        this.utenteDao = utenteDao;
    }

    /**
     * Aggiunge un Mentore a un hackathon dell'Organizzatore.
     *
     * @principale UC Aggiungi mentore.
     * @param idOrganizzatore id dell'utente autenticato, Organizzatore dell'hackathon
     * @param idHackathon     id dell'hackathon
     * @param mailMentore     mail dell'utente da aggiungere come Mentore, già normalizzata
     * @return le informazioni pubbliche del nuovo Mentore
     * @throws RisorsaNonTrovataException       se l'hackathon o l'utente non esistono
     * @throws OperazioneNonConsentitaException se l'utente non è l'Organizzatore dell'hackathon,
     *                                          l'hackathon è concluso, oppure il futuro Mentore
     *                                          fa parte di un team o ha già un incarico
     */
    @Transactional
    public UtenteInfoPubblicheRecord aggiungiMentore(int idOrganizzatore, int idHackathon, String mailMentore) {
        verificaRuolo.richiediOrganizzatoreDelHackathon(idOrganizzatore, idHackathon);
        HackathonPubblicoRecord hackathon = hackathonDao.trovaPerId(idHackathon)
                .orElseThrow(() -> new RisorsaNonTrovataException("Hackathon non trovato."));
        FaseHackathon.di(hackathon.stato()).verificaAggiuntaMentore();

        UtenteRecord mentore = verificaRuolo.richiediCandidatoStaff(mailMentore);
        try {
            moderatoreDao.inserisci(mentore.id(), idHackathon);
        } catch (DuplicateKeyException e) {
            throw new OperazioneNonConsentitaException("L'utente " + mailMentore + " è già assegnato a un hackathon.");
        }
        utenteDao.aggiornaClasse(mentore.id(), ClasseUtente.MENTORE);
        return new UtenteInfoPubblicheRecord(mentore.id(), ClasseUtente.MENTORE, mentore.nomePubblico(), mentore.mail());
    }
}
