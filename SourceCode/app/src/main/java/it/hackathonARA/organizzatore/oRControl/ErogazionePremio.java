package it.hackathonARA.organizzatore.oRControl;

import it.hackathonARA.hackathon.hControl.EventoHackathon;
import it.hackathonARA.hackathon.hControl.OsservatoreHackathon;
import it.hackathonARA.organizzatore.oRBoundary.SistemaPagamento;
import it.hackathonARA.utenteRegistrato.uREntity.NotificaDao;
import org.springframework.stereotype.Component;

/**
 * Eroga il premio in denaro al team vincitore tramite il Sistema di Pagamento:
 * è un <b>ConcreteObserver</b> del pattern Observer.
 * <p>
 * La proclamazione non sa che esiste un pagamento: lo fa partire questo osservatore
 * quando riceve l'evento {@link EventoHackathon.Tipo#VINCITORE_PROCLAMATO}. Dopo il
 * pagamento scrive ai membri del team l'identificativo della transazione.
 *
 * @bce Control
 */
@Component
public class ErogazionePremio implements OsservatoreHackathon {

    private final SistemaPagamento sistemaPagamento;
    private final NotificaDao notificaDao;

    /**
     * Crea l'osservatore. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param sistemaPagamento servizio esterno di pagamento
     * @param notificaDao      accesso alla tabella {@code notifica}
     */
    public ErogazionePremio(SistemaPagamento sistemaPagamento, NotificaDao notificaDao) {
        this.sistemaPagamento = sistemaPagamento;
        this.notificaDao = notificaDao;
    }

    /**
     * Alla proclamazione del vincitore paga il premio e lo comunica al team.
     * Ignora gli altri eventi.
     *
     * @principale Pattern Observer: update, UC Proclama vincitore.
     * @param evento aggiornamento avvenuto
     */
    @Override
    public void aggiorna(EventoHackathon evento) {
        if (evento.tipo() != EventoHackathon.Tipo.VINCITORE_PROCLAMATO) {
            return;
        }
        String transazione = sistemaPagamento.erogaPremio(evento.idTeamVincitore(), evento.nomeTeamVincitore(),
                evento.premio(), "Premio hackathon \"" + evento.nomeHackathon() + "\"");
        notificaDao.notificaMembriTeam(evento.idTeamVincitore(), evento.idHackathon(),
                "Il premio di " + evento.premio().toPlainString() + " euro è stato erogato al tuo team (transazione "
                        + transazione + ").");
    }
}
