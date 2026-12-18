package it.hackathonARA.hackathon.hControl;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Comunica gli aggiornamenti degli hackathon agli osservatori: è il <b>Subject</b>
 * del pattern <b>Observer</b>.
 * <p>
 * Chi cambia un hackathon (avanzamento di stato, proclamazione) chiama soltanto
 * {@link #notifica}: non sa chi riceverà l'evento né cosa ne farà. Aggiungere una
 * reazione nuova, per esempio una mail, vuol dire scrivere un nuovo osservatore,
 * senza toccare le classi che generano gli eventi.
 * <p>
 * All'avvio Spring passa al costruttore tutti i bean che implementano
 * {@link OsservatoreHackathon}, che vengono registrati. La lista è thread-safe:
 * registrazioni e notifiche possono avvenire da richieste diverse.
 *
 * @bce Control
 */
@Component
public class NotificatoreHackathon {

    private final List<OsservatoreHackathon> osservatori = new CopyOnWriteArrayList<>();

    /**
     * Crea il soggetto e registra gli osservatori iniziali.
     *
     * @supporto Costruttore.
     * @param osservatoriIniziali osservatori forniti da Spring, anche nessuno
     */
    public NotificatoreHackathon(List<OsservatoreHackathon> osservatoriIniziali) {
        osservatoriIniziali.forEach(this::registra);
    }

    /**
     * Registra un osservatore. Lo stesso osservatore non viene registrato due volte.
     *
     * @principale Pattern Observer: attach.
     * @param osservatore osservatore da avvisare a ogni aggiornamento
     */
    public void registra(OsservatoreHackathon osservatore) {
        if (!osservatori.contains(osservatore)) {
            osservatori.add(osservatore);
        }
    }

    /**
     * Rimuove un osservatore, che non riceverà più aggiornamenti.
     *
     * @principale Pattern Observer: detach.
     * @param osservatore osservatore da rimuovere
     */
    public void rimuovi(OsservatoreHackathon osservatore) {
        osservatori.remove(osservatore);
    }

    /**
     * Avvisa tutti gli osservatori registrati, nell'ordine di registrazione.
     *
     * @principale Pattern Observer: notify, UC Avanza stato, Proclama vincitore.
     * @param evento aggiornamento avvenuto
     */
    public void notifica(EventoHackathon evento) {
        for (OsservatoreHackathon osservatore : osservatori) {
            osservatore.aggiorna(evento);
        }
    }

    /**
     * Restituisce gli osservatori registrati.
     *
     * @supporto Consultazione, usata nei test.
     * @return copia non modificabile della lista degli osservatori
     */
    public List<OsservatoreHackathon> osservatori() {
        return List.copyOf(osservatori);
    }
}
