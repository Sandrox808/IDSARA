package it.hackathonARA.condiviso;

import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.team.tEntity.TeamDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteRecord;
import org.springframework.stereotype.Component;

/**
 * Controlli sul ruolo dell'utente che esegue un'operazione, comuni a tutti i Control.
 * <p>
 * Il ruolo si legge dalla colonna {@code class} della tabella {@code utente}
 * (vedi {@link ClasseUtente}). Per il Membro del Team si verifica anche che esista
 * la riga in {@code membri_team}, da cui si ricava l'id del team.
 *
 * @bce Control
 */
@Component
public class VerificaRuolo {

    private final UtenteDao utenteDao;
    private final TeamDao teamDao;
    private final HackathonDao hackathonDao;

    /**
     * Crea il componente. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param utenteDao    accesso alla tabella {@code utente}
     * @param teamDao      accesso alle tabelle {@code team} e {@code membri_team}
     * @param hackathonDao accesso alla tabella {@code hackathon}, per i controlli sullo staff
     */
    public VerificaRuolo(UtenteDao utenteDao, TeamDao teamDao, HackathonDao hackathonDao) {
        this.utenteDao = utenteDao;
        this.teamDao = teamDao;
        this.hackathonDao = hackathonDao;
    }

    /**
     * Restituisce l'utente con la mail data, che deve poter entrare nello staff di un hackathon.
     * <p>
     * Ogni account ha un solo scopo: può diventare Giudice o Mentore solo un utente
     * registrato che non fa parte di un team e non ha già un incarico nello staff
     * (classe {@link ClasseUtente#REGISTRATO}).
     *
     * @supporto Controllo del ruolo per l'assegnazione dello staff.
     * @param mail mail dell'utente, già normalizzata in minuscolo
     * @return i dati dell'utente
     * @throws RisorsaNonTrovataException       se nessun utente ha quella mail
     * @throws OperazioneNonConsentitaException se l'utente è in un team o ha già un incarico
     */
    public UtenteRecord richiediCandidatoStaff(String mail) {
        UtenteRecord utente = utenteDao.trovaPerMail(mail)
                .orElseThrow(() -> new RisorsaNonTrovataException("Nessun utente registrato con la mail " + mail + "."));
        if (utente.classe() != ClasseUtente.REGISTRATO) {
            throw new OperazioneNonConsentitaException("L'utente " + mail
                    + " non può entrare nello staff: fa parte di un team o ha già un incarico.");
        }
        return utente;
    }

    /**
     * Verifica che l'utente sia un Membro dello Staff: Organizzatore, Giudice o Mentore.
     *
     * @supporto Controllo del ruolo.
     * @param idUtente id dell'utente autenticato
     * @return i dati dell'utente
     * @throws RisorsaNonTrovataException       se l'utente non esiste
     * @throws OperazioneNonConsentitaException se l'utente non fa parte dello staff
     */
    public UtenteRecord richiediStaff(int idUtente) {
        UtenteRecord utente = richiediUtente(idUtente);
        if (!utente.classe().isStaff()) {
            throw new OperazioneNonConsentitaException("Operazione riservata ai membri dello staff.");
        }
        return utente;
    }

    /**
     * Verifica che l'utente sia assegnato come staff a uno specifico hackathon.
     * La traccia consente allo staff di vedere le sottomissioni solo dei propri hackathon.
     *
     * @supporto Controllo del ruolo sull'hackathon.
     * @param idUtente    id dell'utente autenticato
     * @param idHackathon id dell'hackathon
     * @throws RisorsaNonTrovataException       se l'utente o l'hackathon non esistono
     * @throws OperazioneNonConsentitaException se l'utente non è nello staff di quell'hackathon
     */
    public void richiediStaffDelHackathon(int idUtente, int idHackathon) {
        richiediStaff(idUtente);
        if (hackathonDao.trovaOrganizzatore(idHackathon).isEmpty()) {
            throw new RisorsaNonTrovataException("Hackathon non trovato.");
        }
        if (!hackathonDao.eStaff(idUtente, idHackathon)) {
            throw new OperazioneNonConsentitaException("Non sei assegnato allo staff di questo hackathon.");
        }
    }

    /**
     * Verifica che l'utente sia il Giudice di uno specifico hackathon.
     *
     * @supporto Controllo del ruolo sull'hackathon.
     * @param idUtente    id dell'utente autenticato
     * @param idHackathon id dell'hackathon
     * @throws RisorsaNonTrovataException       se l'utente o l'hackathon non esistono
     * @throws OperazioneNonConsentitaException se l'utente non è il Giudice di quell'hackathon
     */
    public void richiediGiudiceDelHackathon(int idUtente, int idHackathon) {
        richiediClasse(idUtente, ClasseUtente.GIUDICE, "Operazione riservata ai Giudici.");
        if (hackathonDao.trovaOrganizzatore(idHackathon).isEmpty()) {
            throw new RisorsaNonTrovataException("Hackathon non trovato.");
        }
        if (hackathonDao.trovaGiudice(idHackathon).filter(idGiudice -> idGiudice == idUtente).isEmpty()) {
            throw new OperazioneNonConsentitaException("Non sei il Giudice di questo hackathon.");
        }
    }

    /**
     * Verifica che l'utente sia un Mentore assegnato all'hackathon indicato.
     *
     * @supporto Controllo di ruolo per i casi d'uso del Mentore.
     * @param idUtente    id dell'utente autenticato
     * @param idHackathon id dell'hackathon
     * @throws RisorsaNonTrovataException       se l'utente o l'hackathon non esistono
     * @throws OperazioneNonConsentitaException se l'utente non è un Mentore di quell'hackathon
     */
    public void richiediMentoreDelHackathon(int idUtente, int idHackathon) {
        richiediClasse(idUtente, ClasseUtente.MENTORE, "Operazione riservata ai Mentori.");
        if (hackathonDao.trovaOrganizzatore(idHackathon).isEmpty()) {
            throw new RisorsaNonTrovataException("Hackathon non trovato.");
        }
        // Un account Mentore ha solo quel ruolo: essere nello staff vuol dire essere in moderatore.
        if (!hackathonDao.eStaff(idUtente, idHackathon)) {
            throw new OperazioneNonConsentitaException("Non sei un Mentore di questo hackathon.");
        }
    }

    /**
     * Verifica che l'utente sia l'Organizzatore di uno specifico hackathon.
     * Un Organizzatore può gestire solo gli hackathon che ha creato.
     *
     * @supporto Controllo del ruolo sull'hackathon.
     * @param idUtente    id dell'utente autenticato
     * @param idHackathon id dell'hackathon
     * @throws RisorsaNonTrovataException       se l'utente o l'hackathon non esistono
     * @throws OperazioneNonConsentitaException se l'utente non è l'Organizzatore di quell'hackathon
     */
    public void richiediOrganizzatoreDelHackathon(int idUtente, int idHackathon) {
        richiediClasse(idUtente, ClasseUtente.ORGANIZZATORE, "Operazione riservata agli Organizzatori.");
        int idOrganizzatore = hackathonDao.trovaOrganizzatore(idHackathon)
                .orElseThrow(() -> new RisorsaNonTrovataException("Hackathon non trovato."));
        if (idOrganizzatore != idUtente) {
            throw new OperazioneNonConsentitaException("Puoi gestire solo gli hackathon che hai creato.");
        }
    }

    /**
     * Restituisce l'utente con l'id dato, che deve esistere.
     *
     * @supporto Controllo di esistenza.
     * @param idUtente id dell'utente autenticato
     * @return i dati dell'utente
     * @throws RisorsaNonTrovataException se l'utente non esiste
     */
    public UtenteRecord richiediUtente(int idUtente) {
        return utenteDao.trovaPerId(idUtente)
                .orElseThrow(() -> new RisorsaNonTrovataException("Utente non trovato."));
    }

    /**
     * Restituisce l'utente con l'id dato, che deve esistere e avere la classe richiesta.
     *
     * @supporto Controllo del ruolo.
     * @param idUtente        id dell'utente autenticato
     * @param classeRichiesta classe necessaria per l'operazione
     * @param messaggio       messaggio da mostrare se la classe non corrisponde
     * @return i dati dell'utente
     * @throws RisorsaNonTrovataException       se l'utente non esiste
     * @throws OperazioneNonConsentitaException se l'utente ha una classe diversa
     */
    public UtenteRecord richiediClasse(int idUtente, ClasseUtente classeRichiesta, String messaggio) {
        UtenteRecord utente = richiediUtente(idUtente);
        if (utente.classe() != classeRichiesta) {
            throw new OperazioneNonConsentitaException(messaggio);
        }
        return utente;
    }

    /**
     * Verifica che l'utente sia un Membro del Team e restituisce l'id del suo team.
     *
     * @supporto Controllo del ruolo.
     * @param idUtente id dell'utente autenticato
     * @return l'id del team a cui appartiene l'utente
     * @throws RisorsaNonTrovataException       se l'utente non esiste
     * @throws OperazioneNonConsentitaException se l'utente non è un Membro del Team, oppure se
     *                                          la classe e la tabella {@code membri_team} non coincidono
     */
    public int richiediTeamDelMembro(int idUtente) {
        richiediClasse(idUtente, ClasseUtente.MEMBRO_DEL_TEAM,
                "Operazione riservata ai membri di un team: crea un team o accetta un invito.");
        return teamDao.trovaIdTeamDiUtente(idUtente)
                .orElseThrow(() -> new OperazioneNonConsentitaException(
                        "Dati incoerenti: l'utente risulta membro di un team, ma il team non è stato trovato."));
    }
}
