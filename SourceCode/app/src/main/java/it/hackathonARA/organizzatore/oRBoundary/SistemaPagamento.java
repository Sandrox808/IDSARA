package it.hackathonARA.organizzatore.oRBoundary;

import java.math.BigDecimal;

/**
 * Interfaccia verso il <b>Sistema di Pagamento</b>, servizio esterno che eroga il
 * premio in denaro al team vincitore.
 * <p>
 * È una Boundary perché rappresenta un attore esterno: il resto del sistema dipende
 * solo da questa interfaccia, non dal servizio reale. Oggi l'implementazione è
 * {@link PagamentoSimulato}; un servizio vero si collegherà scrivendo un adattatore
 * che implementa questa interfaccia.
 *
 * @bce Boundary
 */
public interface SistemaPagamento {

    /**
     * Chiede al servizio esterno di erogare un premio a un team.
     *
     * @principale Sistema esterno, UC Proclama vincitore.
     * @param idTeam   id del team che riceve il premio
     * @param nomeTeam nome del team, per la causale
     * @param importo  importo in euro
     * @param causale  descrizione del pagamento
     * @return l'identificativo della transazione restituito dal servizio
     */
    String erogaPremio(int idTeam, String nomeTeam, BigDecimal importo, String causale);
}
