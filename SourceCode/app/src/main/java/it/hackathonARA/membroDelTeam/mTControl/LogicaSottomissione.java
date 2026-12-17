package it.hackathonARA.membroDelTeam.mTControl;

import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.hackathon.hControl.FaseHackathon;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.team.tEntity.IscrizioneDao;
import it.hackathonARA.sottomissione.sEntity.SottomissioneDao;
import it.hackathonARA.sottomissione.sEntity.SottomissioneRecord;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;

/**
 * Invio, aggiornamento e consultazione della sottomissione del team.
 * <p>
 * La sottomissione si può inviare e aggiornare solo se il team è iscritto, l'hackathon
 * è nello stato {@link StatoHackathon#IN_CORSO} e la data di fine non è passata.
 * Ogni team ha al massimo una sottomissione per hackathon.
 *
 * @bce Control
 */
@Service
public class LogicaSottomissione {

    private final VerificaRuolo verificaRuolo;
    private final HackathonDao hackathonDao;
    private final IscrizioneDao iscrizioneDao;
    private final SottomissioneDao sottomissioneDao;
    private final Clock orologio;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo    controlli sul ruolo dell'utente
     * @param hackathonDao     accesso alla tabella {@code hackathon}
     * @param iscrizioneDao    accesso alla tabella {@code iscrizione}
     * @param sottomissioneDao accesso alla tabella {@code sottomissione}
     * @param orologio         orologio per confrontare l'ora attuale con la scadenza
     */
    public LogicaSottomissione(VerificaRuolo verificaRuolo, HackathonDao hackathonDao,
                               IscrizioneDao iscrizioneDao, SottomissioneDao sottomissioneDao, Clock orologio) {
        this.verificaRuolo = verificaRuolo;
        this.hackathonDao = hackathonDao;
        this.iscrizioneDao = iscrizioneDao;
        this.sottomissioneDao = sottomissioneDao;
        this.orologio = orologio;
    }

    /**
     * Invia la prima sottomissione del team per un hackathon.
     *
     * @principale UC Invia sottomissione.
     * @param idUtente    id dell'utente autenticato, che deve essere membro di un team
     * @param idHackathon id dell'hackathon
     * @param contenuto   contenuto della consegna, per esempio il link al repository
     * @throws RisorsaNonTrovataException       se l'utente o l'hackathon non esistono
     * @throws OperazioneNonConsentitaException se il team non è iscritto, la consegna è chiusa
     *                                          o il team ha già inviato una sottomissione
     */
    @Transactional
    public void inviaSottomissione(int idUtente, int idHackathon, String contenuto) {
        int idTeam = richiediTeamIscritto(idUtente, idHackathon);
        verificaConsegnaAperta(idHackathon);
        if (sottomissioneDao.trova(idTeam, idHackathon).isPresent()) {
            throw giaInviata();
        }
        try {
            sottomissioneDao.inserisci(idTeam, idHackathon, contenuto, OffsetDateTime.now(orologio));
        } catch (DuplicateKeyException e) {
            // Due membri dello stesso team hanno inviato nello stesso momento.
            throw giaInviata();
        }
    }

    /**
     * Sostituisce il contenuto della sottomissione già inviata dal team.
     *
     * @principale UC Aggiorna sottomissione.
     * @param idUtente    id dell'utente autenticato, che deve essere membro di un team
     * @param idHackathon id dell'hackathon
     * @param contenuto   nuovo contenuto della consegna
     * @throws RisorsaNonTrovataException       se l'utente, l'hackathon o la sottomissione non esistono
     * @throws OperazioneNonConsentitaException se il team non è iscritto o la consegna è chiusa
     */
    @Transactional
    public void aggiornaSottomissione(int idUtente, int idHackathon, String contenuto) {
        int idTeam = richiediTeamIscritto(idUtente, idHackathon);
        verificaConsegnaAperta(idHackathon);
        if (sottomissioneDao.aggiorna(idTeam, idHackathon, contenuto, OffsetDateTime.now(orologio)) == 0) {
            throw new RisorsaNonTrovataException(
                    "Il team non ha ancora inviato una sottomissione per questo hackathon.");
        }
    }

    /**
     * Restituisce la sottomissione del team per un hackathon.
     *
     * @principale UC Visualizza sottomissione.
     * @param idUtente    id dell'utente autenticato, che deve essere membro di un team
     * @param idHackathon id dell'hackathon
     * @return la sottomissione del team
     * @throws RisorsaNonTrovataException       se l'utente o la sottomissione non esistono
     * @throws OperazioneNonConsentitaException se il team non è iscritto all'hackathon
     */
    public SottomissioneRecord visualizzaSottomissione(int idUtente, int idHackathon) {
        int idTeam = richiediTeamIscritto(idUtente, idHackathon);
        return sottomissioneDao.trova(idTeam, idHackathon)
                .orElseThrow(() -> new RisorsaNonTrovataException(
                        "Il team non ha ancora inviato una sottomissione per questo hackathon."));
    }

    /**
     * Verifica che l'utente sia membro di un team iscritto all'hackathon.
     *
     * @supporto Controllo sul ruolo e sull'iscrizione.
     * @param idUtente    id dell'utente autenticato
     * @param idHackathon id dell'hackathon
     * @return l'id del team dell'utente
     * @throws OperazioneNonConsentitaException se l'utente non è in un team o il team non è iscritto
     */
    private int richiediTeamIscritto(int idUtente, int idHackathon) {
        int idTeam = verificaRuolo.richiediTeamDelMembro(idUtente);
        if (!iscrizioneDao.esiste(idTeam, idHackathon)) {
            throw new OperazioneNonConsentitaException("Il tuo team non è iscritto a questo hackathon.");
        }
        return idTeam;
    }

    /**
     * Verifica che la consegna sia aperta. La decisione spetta alla fase corrente
     * dell'hackathon (pattern State): solo {@code FaseInCorso} la consente, e solo
     * fino alla data di fine.
     *
     * @supporto Controllo sullo stato dell'hackathon.
     * @param idHackathon id dell'hackathon
     * @throws RisorsaNonTrovataException       se l'hackathon non esiste
     * @throws OperazioneNonConsentitaException se l'hackathon non è in corso o la scadenza è passata
     */
    private void verificaConsegnaAperta(int idHackathon) {
        HackathonPubblicoRecord hackathon = hackathonDao.trovaPerId(idHackathon)
                .orElseThrow(() -> new RisorsaNonTrovataException("Hackathon non trovato."));
        FaseHackathon.di(hackathon.stato()).verificaConsegna(hackathon, OffsetDateTime.now(orologio));
    }

    /**
     * Crea l'eccezione per la sottomissione già inviata, usata in due punti di {@link #inviaSottomissione}.
     *
     * @supporto Costruzione del messaggio di errore.
     * @return l'eccezione da lanciare
     */
    private OperazioneNonConsentitaException giaInviata() {
        return new OperazioneNonConsentitaException(
                "Il team ha già inviato una sottomissione: usa l'aggiornamento per modificarla.");
    }
}
