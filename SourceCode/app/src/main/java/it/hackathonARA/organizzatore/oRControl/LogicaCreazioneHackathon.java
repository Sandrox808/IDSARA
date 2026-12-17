package it.hackathonARA.organizzatore.oRControl;

import it.hackathonARA.condiviso.ClasseUtente;
import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.ModeratoreDao;
import it.hackathonARA.hackathon.hEntity.NuovoHackathon;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteDao;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Creazione di un hackathon da parte dell'Organizzatore, con il suo Giudice e i suoi Mentori.
 * <p>
 * Nel pattern <b>Builder</b> questa classe ha il ruolo di <b>director</b>: conosce
 * l'ordine dei passi di costruzione ({@link #costruisci}), usa il
 * {@link NuovoHackathon.Builder} per ottenere un oggetto valido e lo consegna ai DAO.
 * Le regole che dipendono dal database (lo staff esiste ed è libero) e dall'ora
 * corrente stanno qui, non nel Builder.
 *
 * @bce Control
 */
@Service
public class LogicaCreazioneHackathon {

    private final VerificaRuolo verificaRuolo;
    private final HackathonDao hackathonDao;
    private final ModeratoreDao moderatoreDao;
    private final UtenteDao utenteDao;
    private final Clock orologio;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo controlli sul ruolo dell'utente
     * @param hackathonDao  accesso alla tabella {@code hackathon}
     * @param moderatoreDao accesso alla tabella {@code moderatore}, che assegna i Mentori
     * @param utenteDao     accesso alla tabella {@code utente}, per cambiare la classe dello staff
     * @param orologio      orologio per confrontare le date con l'ora attuale
     */
    public LogicaCreazioneHackathon(VerificaRuolo verificaRuolo, HackathonDao hackathonDao,
                                    ModeratoreDao moderatoreDao, UtenteDao utenteDao, Clock orologio) {
        this.verificaRuolo = verificaRuolo;
        this.hackathonDao = hackathonDao;
        this.moderatoreDao = moderatoreDao;
        this.utenteDao = utenteDao;
        this.orologio = orologio;
    }

    /**
     * Crea un nuovo hackathon nello stato {@code IN_ISCRIZIONE}, con l'utente come Organizzatore.
     * <p>
     * In un'unica transazione salva l'hackathon con il Giudice, assegna i Mentori e
     * cambia la classe dello staff (Registrato → Giudice o Mentore). Se un passo fallisce,
     * non resta niente a metà.
     *
     * @principale UC Crea hackathon.
     * @param idOrganizzatore id dell'utente autenticato, che deve essere un Organizzatore
     * @param dati            dati inseriti dall'Organizzatore, con le mail già normalizzate
     * @return le informazioni pubbliche dell'hackathon creato, con l'id generato
     * @throws RisorsaNonTrovataException       se l'Organizzatore o un membro dello staff non esistono
     * @throws OperazioneNonConsentitaException se l'utente non è un Organizzatore, oppure un membro
     *                                          dello staff fa parte di un team o ha già un incarico
     * @throws DatiNonValidiException           se i dati non sono validi o le iscrizioni
     *                                          si chiuderebbero nel passato
     */
    @Transactional
    public HackathonPubblicoRecord creaHackathon(int idOrganizzatore, DatiNuovoHackathon dati) {
        verificaRuolo.richiediClasse(idOrganizzatore, ClasseUtente.ORGANIZZATORE,
                "Solo un Organizzatore può creare un hackathon.");

        int idGiudice = idCandidato(dati.mailGiudice());
        List<Integer> idMentori = dati.mailMentori().stream().map(this::idCandidato).toList();

        NuovoHackathon hackathon = costruisci(idOrganizzatore, dati, idGiudice, idMentori);
        verificaIscrizioniFuture(hackathon);

        try {
            int id = hackathonDao.inserisci(hackathon);
            utenteDao.aggiornaClasse(hackathon.idGiudice(), ClasseUtente.GIUDICE);
            for (int idMentore : hackathon.idMentori()) {
                moderatoreDao.inserisci(idMentore, id);
                utenteDao.aggiornaClasse(idMentore, ClasseUtente.MENTORE);
            }
            return hackathon.comeRecordPubblico(id);
        } catch (DuplicateKeyException e) {
            // Richiesta contemporanea: un altro Organizzatore ha appena scelto la stessa persona.
            throw new OperazioneNonConsentitaException(
                    "Un membro dello staff scelto è appena stato assegnato a un altro hackathon.");
        }
    }

    /**
     * Guida il Builder passo per passo: è il compito del director nel pattern Builder.
     * I campi facoltativi si passano sempre; se sono vuoti il Builder li tratta come assenti.
     *
     * @supporto Costruzione dell'hackathon con il Builder.
     * @param idOrganizzatore id dell'Organizzatore
     * @param dati            dati inseriti dall'Organizzatore
     * @param idGiudice       id del Giudice, ricavato dalla sua mail
     * @param idMentori       id dei Mentori, ricavati dalle loro mail
     * @return l'hackathon costruito e validato
     * @throws DatiNonValidiException se i dati non sono validi
     */
    private NuovoHackathon costruisci(int idOrganizzatore, DatiNuovoHackathon dati,
                                      int idGiudice, List<Integer> idMentori) {
        return NuovoHackathon.builder()
                .organizzatore(idOrganizzatore)
                .nome(dati.nome())
                .regolamento(dati.regolamento())
                .fineIscrizioni(dati.dataFineIscrizione())
                .periodo(dati.dataInizio(), dati.dataFine())
                .dimensioneTeamMassima(dati.dimensioneTeamMassima())
                .luogo(dati.luogo())
                .premio(dati.premio())
                .giudice(idGiudice)
                .mentori(idMentori)
                .build();
    }

    /**
     * Ricava l'id di un futuro membro dello staff dalla sua mail, controllando che sia libero.
     *
     * @supporto Controllo dello staff scelto.
     * @param mail mail dell'utente
     * @return l'id dell'utente
     * @throws RisorsaNonTrovataException       se nessun utente ha quella mail
     * @throws OperazioneNonConsentitaException se l'utente è in un team o ha già un incarico
     */
    private int idCandidato(String mail) {
        return verificaRuolo.richiediCandidatoStaff(mail).id();
    }

    /**
     * Controlla che le iscrizioni si chiudano nel futuro: un hackathon con le iscrizioni
     * già scadute non potrebbe mai avere team.
     *
     * @supporto Controllo legato all'ora corrente, che il Builder non conosce.
     * @param hackathon hackathon appena costruito
     * @throws DatiNonValidiException se la data di fine iscrizioni non è nel futuro
     */
    private void verificaIscrizioniFuture(NuovoHackathon hackathon) {
        if (!hackathon.dataFineIscrizione().isAfter(OffsetDateTime.now(orologio))) {
            throw new DatiNonValidiException("La data di fine iscrizioni deve essere nel futuro.");
        }
    }
}
