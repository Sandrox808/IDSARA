package it.hackathonARA.organizzatore.oRBoundary;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Implementazione simulata del {@link SistemaPagamento}: non muove denaro, scrive
 * il pagamento nel log e restituisce un identificativo di transazione inventato.
 * <p>
 * Serve finché il progetto non è collegato a un servizio di pagamento reale.
 *
 * @bce Boundary
 */
@Component
public class PagamentoSimulato implements SistemaPagamento {

    private static final Logger LOG = LoggerFactory.getLogger(PagamentoSimulato.class);

    /**
     * Crea il servizio simulato.
     *
     * @supporto Costruttore.
     */
    public PagamentoSimulato() {
    }

    /**
     * Simula l'erogazione del premio.
     *
     * @principale Sistema esterno, UC Proclama vincitore.
     * @param idTeam   id del team che riceve il premio
     * @param nomeTeam nome del team, per la causale
     * @param importo  importo in euro
     * @param causale  descrizione del pagamento
     * @return un identificativo di transazione simulato, che inizia con {@code SIM-}
     */
    @Override
    public String erogaPremio(int idTeam, String nomeTeam, BigDecimal importo, String causale) {
        String transazione = "SIM-" + UUID.randomUUID();
        LOG.info("Pagamento simulato {}: {} euro al team {} ({}), causale: {}",
                transazione, importo.toPlainString(), nomeTeam, idTeam, causale);
        return transazione;
    }
}
