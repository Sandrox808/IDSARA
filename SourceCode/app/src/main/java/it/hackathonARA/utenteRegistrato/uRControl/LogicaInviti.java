package it.hackathonARA.utenteRegistrato.uRControl;

import it.hackathonARA.condiviso.ClasseUtente;
import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.team.tEntity.IscrizioneDao;
import it.hackathonARA.team.tEntity.TeamDao;
import it.hackathonARA.team.tEntity.TeamRecord;
import it.hackathonARA.utenteRegistrato.uREntity.InvitoDao;
import it.hackathonARA.utenteRegistrato.uREntity.InvitoRecord;
import it.hackathonARA.utenteRegistrato.uREntity.StatoInvito;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteDao;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteRecord;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.OptionalInt;

/**
 * Gestione degli inviti a unirsi a un team.
 * <p>
 * Regole:
 * <ul>
 *   <li>invita solo chi è già membro di un team, e invita a entrare nel proprio team;</li>
 *   <li>si può invitare solo un Utente Registrato che non fa parte di nessun team;</li>
 *   <li>chi accetta passa alla classe {@link ClasseUtente#MEMBRO_DEL_TEAM} e i suoi altri
 *       inviti in attesa vengono annullati, perché un utente appartiene a un solo team;</li>
 *   <li>se il team è iscritto a un hackathon non concluso, non può superarne la dimensione massima.</li>
 * </ul>
 *
 * @bce Control
 */
@Service
public class LogicaInviti {

    private final VerificaRuolo verificaRuolo;
    private final UtenteDao utenteDao;
    private final TeamDao teamDao;
    private final InvitoDao invitoDao;
    private final IscrizioneDao iscrizioneDao;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo controlli sul ruolo dell'utente
     * @param utenteDao     accesso alla tabella {@code utente}
     * @param teamDao       accesso alle tabelle {@code team} e {@code membri_team}
     * @param invitoDao     accesso alla tabella {@code invito}
     * @param iscrizioneDao accesso alla tabella {@code iscrizione}
     */
    public LogicaInviti(VerificaRuolo verificaRuolo, UtenteDao utenteDao, TeamDao teamDao,
                        InvitoDao invitoDao, IscrizioneDao iscrizioneDao) {
        this.verificaRuolo = verificaRuolo;
        this.utenteDao = utenteDao;
        this.teamDao = teamDao;
        this.invitoDao = invitoDao;
        this.iscrizioneDao = iscrizioneDao;
    }

    /**
     * Invita un utente, indicato dalla sua mail, a unirsi al team del mittente.
     *
     * @principale UC Invita utente.
     * @param idMittente      id dell'utente autenticato, che deve essere membro di un team
     * @param mailDestinatario mail dell'utente da invitare, già normalizzata in minuscolo
     * @return l'id dell'invito creato
     * @throws RisorsaNonTrovataException       se il mittente non esiste o nessun utente ha quella mail
     * @throws OperazioneNonConsentitaException se il mittente non è in un team, invita se stesso,
     *                                          il destinatario non è libero, l'invito esiste già
     *                                          o il team è al completo
     */
    @Transactional
    public int invitaUtente(int idMittente, String mailDestinatario) {
        int idTeam = verificaRuolo.richiediTeamDelMembro(idMittente);
        UtenteRecord destinatario = utenteDao.trovaPerMail(mailDestinatario)
                .orElseThrow(() -> new RisorsaNonTrovataException("Nessun utente registrato con questa mail."));

        if (destinatario.id() == idMittente) {
            throw new OperazioneNonConsentitaException("Non puoi invitare te stesso.");
        }
        if (destinatario.classe() != ClasseUtente.REGISTRATO) {
            throw new OperazioneNonConsentitaException(
                    "L'utente fa già parte di un team oppure è un membro dello staff: non può essere invitato.");
        }
        if (invitoDao.esisteInAttesa(idTeam, destinatario.id())) {
            throw invitoGiaInviato();
        }
        verificaSpazioNelTeam(idTeam);

        try {
            return invitoDao.inserisci(idTeam, idMittente, destinatario.id());
        } catch (DuplicateKeyException e) {
            // Due inviti contemporanei: l'indice invito_in_attesa_unico blocca il secondo.
            throw invitoGiaInviato();
        }
    }

    /**
     * Elenca gli inviti in attesa ricevuti dall'utente.
     *
     * @principale UC Visualizza inviti.
     * @param idUtente id dell'utente autenticato
     * @return gli inviti in attesa, dal più recente; lista vuota se non ce ne sono
     * @throws RisorsaNonTrovataException se l'utente non esiste
     */
    public List<InvitoRecord> visualizzaInvitiRicevuti(int idUtente) {
        verificaRuolo.richiediUtente(idUtente);
        return invitoDao.elencaInAttesaPerDestinatario(idUtente);
    }

    /**
     * Accetta un invito: l'utente entra nel team e diventa Membro del Team.
     *
     * @principale UC Accetta invito.
     * @param idUtente id dell'utente autenticato, destinatario dell'invito
     * @param idInvito id dell'invito da accettare
     * @return il team in cui l'utente è entrato
     * @throws RisorsaNonTrovataException       se l'utente o l'invito non esistono, oppure l'invito
     *                                          è indirizzato a un altro utente
     * @throws OperazioneNonConsentitaException se l'invito non è più in attesa, l'utente fa già
     *                                          parte di un team o il team è al completo
     */
    @Transactional
    public TeamRecord accettaInvito(int idUtente, int idInvito) {
        InvitoRecord invito = richiediInvitoInAttesa(idUtente, idInvito);
        verificaRuolo.richiediClasse(idUtente, ClasseUtente.REGISTRATO,
                "Fai già parte di un team: un utente può appartenere a un solo team.");
        verificaSpazioNelTeam(invito.idTeam());

        try {
            teamDao.aggiungiMembro(invito.idTeam(), idUtente);
        } catch (DuplicateKeyException e) {
            throw new OperazioneNonConsentitaException(
                    "Fai già parte di un team: un utente può appartenere a un solo team.");
        }
        utenteDao.aggiornaClasse(idUtente, ClasseUtente.MEMBRO_DEL_TEAM);
        invitoDao.aggiornaStato(idInvito, StatoInvito.ACCETTATO);
        invitoDao.annullaInAttesaPerDestinatario(idUtente);
        return new TeamRecord(invito.idTeam(), invito.nomeTeam());
    }

    /**
     * Rifiuta un invito.
     *
     * @principale UC Rifiuta invito.
     * @param idUtente id dell'utente autenticato, destinatario dell'invito
     * @param idInvito id dell'invito da rifiutare
     * @throws RisorsaNonTrovataException       se l'invito non esiste o è indirizzato a un altro utente
     * @throws OperazioneNonConsentitaException se l'invito non è più in attesa
     */
    @Transactional
    public void rifiutaInvito(int idUtente, int idInvito) {
        richiediInvitoInAttesa(idUtente, idInvito);
        invitoDao.aggiornaStato(idInvito, StatoInvito.RIFIUTATO);
    }

    /**
     * Restituisce l'invito se esiste, è indirizzato all'utente ed è ancora in attesa.
     * <p>
     * Un invito destinato a un altro utente viene trattato come inesistente, per non
     * rivelare informazioni sugli inviti altrui.
     *
     * @supporto Controllo sull'invito.
     * @param idUtente id dell'utente che risponde all'invito
     * @param idInvito id dell'invito
     * @return l'invito in attesa
     * @throws RisorsaNonTrovataException       se l'invito non esiste o non è dell'utente
     * @throws OperazioneNonConsentitaException se l'invito non è più in attesa
     */
    private InvitoRecord richiediInvitoInAttesa(int idUtente, int idInvito) {
        InvitoRecord invito = invitoDao.trovaPerId(idInvito)
                .filter(trovato -> trovato.idDestinatario() == idUtente)
                .orElseThrow(() -> new RisorsaNonTrovataException("Invito non trovato."));
        if (invito.stato() != StatoInvito.IN_ATTESA) {
            throw new OperazioneNonConsentitaException(
                    "L'invito non è più in attesa di risposta (stato: " + invito.stato() + ").");
        }
        return invito;
    }

    /**
     * Verifica che il team possa accogliere un nuovo membro senza superare la dimensione
     * massima degli hackathon non conclusi a cui è iscritto.
     *
     * @supporto Controllo sulla dimensione del team.
     * @param idTeam id del team
     * @throws OperazioneNonConsentitaException se il team ha già raggiunto il limite
     */
    private void verificaSpazioNelTeam(int idTeam) {
        OptionalInt limite = iscrizioneDao.limiteDimensioneTeam(idTeam);
        if (limite.isPresent() && teamDao.contaMembri(idTeam) >= limite.getAsInt()) {
            throw new OperazioneNonConsentitaException(
                    "Il team ha già raggiunto la dimensione massima (" + limite.getAsInt()
                            + " membri) di un hackathon a cui è iscritto.");
        }
    }

    /**
     * Crea l'eccezione per l'invito già presente, usata in due punti di {@link #invitaUtente}.
     *
     * @supporto Costruzione del messaggio di errore.
     * @return l'eccezione da lanciare
     */
    private OperazioneNonConsentitaException invitoGiaInviato() {
        return new OperazioneNonConsentitaException("Hai già invitato questo utente: l'invito è in attesa di risposta.");
    }
}
