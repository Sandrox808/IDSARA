package it.hackathonARA.utenteRegistrato.uRControl;

import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteInfoPubblicheRecord;
import org.springframework.stereotype.Service;

/**
 * Lettura del profilo dell'utente autenticato.
 * <p>
 * Il ruolo di un utente cambia nel tempo (per esempio diventa Membro del Team quando
 * crea un team o accetta un invito). Per questo il token JWT contiene solo l'id, e il
 * client chiede qui il ruolo aggiornato per decidere quali operazioni mostrare.
 *
 * @bce Control
 */
@Service
public class LogicaProfilo {

    private final VerificaRuolo verificaRuolo;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo controlli sul ruolo dell'utente
     */
    public LogicaProfilo(VerificaRuolo verificaRuolo) {
        this.verificaRuolo = verificaRuolo;
    }

    /**
     * Restituisce i dati dell'utente autenticato, senza la password.
     *
     * @principale UC Visualizza profilo.
     * @param idUtente id dell'utente autenticato
     * @return id, ruolo attuale, nome pubblico e mail
     * @throws RisorsaNonTrovataException se l'utente non esiste più
     */
    public UtenteInfoPubblicheRecord visualizzaProfilo(int idUtente) {
        return verificaRuolo.richiediUtente(idUtente).informazioniPubbliche();
    }
}
