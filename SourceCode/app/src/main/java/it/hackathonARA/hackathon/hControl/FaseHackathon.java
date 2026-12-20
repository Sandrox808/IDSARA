package it.hackathonARA.hackathon.hControl;

import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;

import java.time.OffsetDateTime;

/**
 * Fase del ciclo di vita di un hackathon: è lo <b>State</b> astratto del pattern <b>State</b>.
 * <p>
 * Ogni sottoclasse rappresenta uno stato e decide quali operazioni sono consentite
 * e quale stato viene dopo. Chi usa l'hackathon non confronta più lo stato a mano
 * ({@code if (stato == IN_CORSO) ...}): chiede alla fase corrente con
 * {@link #di(StatoHackathon)} e poi, per esempio, {@link #verificaConsegna}.
 * <p>
 * Per impostazione predefinita ogni operazione è <b>vietata</b>: le sottoclassi
 * ridefiniscono solo i metodi che nel loro stato sono consentiti. Così aggiungere
 * un'operazione nuova non la rende permessa per errore in uno stato dimenticato.
 * <p>
 * Le fasi non hanno dati propri: ne esiste una sola istanza per stato.
 * Lo stato si salva nel database come {@link StatoHackathon}, la fase si ricava da lì.
 *
 * <table>
 *   <caption>Operazioni consentite per fase</caption>
 *   <tr><th>Fase</th><th>Iscrizione</th><th>Consegna</th><th>Supporto</th><th>Valutazione</th><th>Nuovi mentori e segnalazioni</th><th>Avanza a</th></tr>
 *   <tr><td>{@link FaseIscrizione}</td><td>sì, fino alla scadenza</td><td>no</td><td>no</td><td>no</td><td>sì</td><td>in corso, dopo la scadenza iscrizioni</td></tr>
 *   <tr><td>{@link FaseInCorso}</td><td>no</td><td>sì, fino alla data di fine</td><td>sì</td><td>no</td><td>sì</td><td>in valutazione, dopo la data di fine</td></tr>
 *   <tr><td>{@link FaseValutazione}</td><td>no</td><td>no</td><td>no</td><td>sì</td><td>sì</td><td>concluso, solo con la proclamazione</td></tr>
 *   <tr><td>{@link FaseConclusa}</td><td>no</td><td>no</td><td>no</td><td>no</td><td>no</td><td>nessuno</td></tr>
 * </table>
 *
 * @bce Control
 */
public abstract sealed class FaseHackathon permits FaseIscrizione, FaseInCorso, FaseValutazione, FaseConclusa {

    private static final FaseHackathon ISCRIZIONE = new FaseIscrizione();
    private static final FaseHackathon IN_CORSO = new FaseInCorso();
    private static final FaseHackathon VALUTAZIONE = new FaseValutazione();
    private static final FaseHackathon CONCLUSA = new FaseConclusa();

    /**
     * Costruttore riservato alle quattro fasi concrete.
     *
     * @supporto Costruttore.
     */
    FaseHackathon() {
    }

    /**
     * Restituisce la fase che corrisponde a uno stato salvato nel database.
     *
     * @principale Pattern State: ricava lo stato concreto dal valore salvato.
     * @param stato stato dell'hackathon
     * @return la fase corrispondente
     */
    public static FaseHackathon di(StatoHackathon stato) {
        return switch (stato) {
            case IN_ISCRIZIONE -> ISCRIZIONE;
            case IN_CORSO -> IN_CORSO;
            case IN_VALUTAZIONE -> VALUTAZIONE;
            case CONCLUSO -> CONCLUSA;
        };
    }

    /**
     * Restituisce lo stato da salvare nel database per questa fase.
     *
     * @principale Pattern State: valore persistente della fase.
     * @return lo stato corrispondente
     */
    public abstract StatoHackathon stato();

    /**
     * Verifica che un team possa iscriversi all'hackathon.
     *
     * @principale Pattern State: operazione dipendente dallo stato, UC Iscrivi team.
     * @param hackathon hackathon a cui iscriversi
     * @param adesso    data e ora attuali
     * @throws OperazioneNonConsentitaException se l'iscrizione non è consentita
     */
    public void verificaIscrizione(HackathonPubblicoRecord hackathon, OffsetDateTime adesso) {
        throw vietata("Le iscrizioni a questo hackathon non sono aperte");
    }

    /**
     * Verifica che un team possa inviare o aggiornare la sottomissione.
     *
     * @principale Pattern State: operazione dipendente dallo stato, UC Invia e Aggiorna sottomissione.
     * @param hackathon hackathon della sottomissione
     * @param adesso    data e ora attuali
     * @throws OperazioneNonConsentitaException se la consegna non è consentita
     */
    public void verificaConsegna(HackathonPubblicoRecord hackathon, OffsetDateTime adesso) {
        throw vietata("La sottomissione si può inviare o aggiornare solo mentre l'hackathon è in corso");
    }

    /**
     * Verifica che il Giudice possa valutare le sottomissioni.
     *
     * @principale Pattern State: operazione dipendente dallo stato, UC Valuta sottomissione.
     * @throws OperazioneNonConsentitaException se la valutazione non è consentita
     */
    public void verificaValutazione() {
        throw vietata("Le sottomissioni si valutano solo quando l'hackathon è in valutazione");
    }

    /**
     * Verifica che l'Organizzatore possa aggiungere un Mentore.
     * Consentito in ogni fase tranne quella conclusa.
     *
     * @principale Pattern State: operazione dipendente dallo stato, UC Aggiungi mentore.
     * @throws OperazioneNonConsentitaException se l'aggiunta non è consentita
     */
    public void verificaAggiuntaMentore() {
        // Consentita per impostazione predefinita: solo la fase conclusa la vieta.
    }

    /**
     * Verifica che si possano chiedere e gestire richieste di supporto (richiesta del
     * team, proposta di call del Mentore). Il supporto serve mentre i team lavorano.
     *
     * @principale Pattern State: operazione dipendente dallo stato, UC Invia richiesta di supporto e Proponi call.
     * @throws OperazioneNonConsentitaException se il supporto non è consentito
     */
    public void verificaSupporto() {
        throw vietata("Il supporto dei Mentori è disponibile solo mentre l'hackathon è in corso");
    }

    /**
     * Verifica che un Mentore possa segnalare un team all'Organizzatore.
     * Consentito in ogni fase tranne quella conclusa.
     *
     * @principale Pattern State: operazione dipendente dallo stato, UC Segnala team.
     * @throws OperazioneNonConsentitaException se la segnalazione non è consentita
     */
    public void verificaSegnalazione() {
        // Consentita per impostazione predefinita: solo la fase conclusa la vieta.
    }

    /**
     * Passa alla fase successiva su richiesta dell'Organizzatore.
     *
     * @principale Pattern State: transizione di stato, UC Avanza stato.
     * @param hackathon hackathon da far avanzare
     * @param adesso    data e ora attuali
     * @return la fase successiva
     * @throws OperazioneNonConsentitaException se da questa fase non si può avanzare ora
     */
    public FaseHackathon avanza(HackathonPubblicoRecord hackathon, OffsetDateTime adesso) {
        throw vietata("Da questo stato l'hackathon non può avanzare");
    }

    /**
     * Conclude l'hackathon con la proclamazione del vincitore.
     *
     * @principale Pattern State: transizione di stato, UC Proclama vincitore.
     * @return la fase conclusa
     * @throws OperazioneNonConsentitaException se il vincitore non si può proclamare in questa fase
     */
    public FaseHackathon concludi() {
        throw vietata("Il vincitore si proclama solo quando l'hackathon è in valutazione");
    }

    /**
     * Crea l'eccezione per un'operazione vietata, aggiungendo lo stato corrente al messaggio.
     *
     * @supporto Costruzione del messaggio di errore.
     * @param motivo descrizione dell'operazione vietata
     * @return l'eccezione da lanciare
     */
    OperazioneNonConsentitaException vietata(String motivo) {
        return new OperazioneNonConsentitaException(motivo + " (stato attuale: " + stato() + ").");
    }
}
