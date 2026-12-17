package it.hackathonARA.membroDelTeam.mTControl;

import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.hackathon.hControl.FaseHackathon;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.team.tEntity.IscrizioneDao;
import it.hackathonARA.team.tEntity.TeamDao;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Iscrizione del team agli hackathon e consultazione degli hackathon a cui è iscritto.
 * <p>
 * Un team si può iscrivere solo se l'hackathon è nello stato
 * {@link StatoHackathon#IN_ISCRIZIONE}, la scadenza delle iscrizioni non è passata e
 * il numero di membri non supera la dimensione massima dell'hackathon.
 *
 * @bce Control
 */
@Service
public class LogicaIscrizioneHackathon {

    private final VerificaRuolo verificaRuolo;
    private final HackathonDao hackathonDao;
    private final IscrizioneDao iscrizioneDao;
    private final TeamDao teamDao;
    private final Clock orologio;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo controlli sul ruolo dell'utente
     * @param hackathonDao  accesso alla tabella {@code hackathon}
     * @param iscrizioneDao accesso alla tabella {@code iscrizione}
     * @param teamDao       accesso alle tabelle {@code team} e {@code membri_team}
     * @param orologio      orologio per confrontare l'ora attuale con le scadenze
     */
    public LogicaIscrizioneHackathon(VerificaRuolo verificaRuolo, HackathonDao hackathonDao,
                                     IscrizioneDao iscrizioneDao, TeamDao teamDao, Clock orologio) {
        this.verificaRuolo = verificaRuolo;
        this.hackathonDao = hackathonDao;
        this.iscrizioneDao = iscrizioneDao;
        this.teamDao = teamDao;
        this.orologio = orologio;
    }

    /**
     * Iscrive il team dell'utente a un hackathon.
     *
     * @principale UC Iscrivi team.
     * @param idUtente    id dell'utente autenticato, che deve essere membro di un team
     * @param idHackathon id dell'hackathon
     * @throws RisorsaNonTrovataException       se l'utente o l'hackathon non esistono
     * @throws OperazioneNonConsentitaException se l'utente non è in un team, le iscrizioni sono
     *                                          chiuse, il team è già iscritto o ha troppi membri
     */
    @Transactional
    public void iscriviTeam(int idUtente, int idHackathon) {
        int idTeam = verificaRuolo.richiediTeamDelMembro(idUtente);
        HackathonPubblicoRecord hackathon = hackathonDao.trovaPerId(idHackathon)
                .orElseThrow(() -> new RisorsaNonTrovataException("Hackathon non trovato."));

        verificaIscrizioniAperte(hackathon);
        if (iscrizioneDao.esiste(idTeam, idHackathon)) {
            throw giaIscritto();
        }
        int membri = teamDao.contaMembri(idTeam);
        if (membri > hackathon.dimensioneTeamMassima()) {
            throw new OperazioneNonConsentitaException("Il team ha " + membri + " membri, ma l'hackathon ne ammette al massimo "
                    + hackathon.dimensioneTeamMassima() + ".");
        }

        try {
            iscrizioneDao.inserisci(idTeam, idHackathon);
        } catch (DuplicateKeyException e) {
            // Due membri dello stesso team hanno iscritto il team nello stesso momento.
            throw giaIscritto();
        }
    }

    /**
     * Elenca gli hackathon a cui è iscritto il team dell'utente.
     *
     * @principale UC Consulta hackathon iscritti.
     * @param idUtente id dell'utente autenticato, che deve essere membro di un team
     * @return gli hackathon ordinati per data di inizio, lista vuota se il team non è iscritto a nessuno
     * @throws RisorsaNonTrovataException       se l'utente non esiste
     * @throws OperazioneNonConsentitaException se l'utente non è in un team
     */
    public List<HackathonPubblicoRecord> visualizzaHackathonIscritti(int idUtente) {
        int idTeam = verificaRuolo.richiediTeamDelMembro(idUtente);
        return hackathonDao.elencaPerTeam(idTeam);
    }

    /**
     * Verifica che le iscrizioni all'hackathon siano aperte. La decisione spetta alla
     * fase corrente dell'hackathon (pattern State): solo {@code FaseIscrizione} la consente,
     * e solo prima della scadenza.
     *
     * @supporto Controllo sullo stato dell'hackathon.
     * @param hackathon hackathon a cui iscriversi
     * @throws OperazioneNonConsentitaException se le iscrizioni sono chiuse
     */
    private void verificaIscrizioniAperte(HackathonPubblicoRecord hackathon) {
        FaseHackathon.di(hackathon.stato()).verificaIscrizione(hackathon, OffsetDateTime.now(orologio));
    }

    /**
     * Crea l'eccezione per il team già iscritto, usata in due punti di {@link #iscriviTeam}.
     *
     * @supporto Costruzione del messaggio di errore.
     * @return l'eccezione da lanciare
     */
    private OperazioneNonConsentitaException giaIscritto() {
        return new OperazioneNonConsentitaException("Il team è già iscritto a questo hackathon.");
    }
}
