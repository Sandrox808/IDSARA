package it.hackathonARA.utenteRegistrato.uRControl;

import it.hackathonARA.utenteRegistrato.uREntity.uRInformazioniPubblicheRecord;
import it.hackathonARA.utenteRegistrato.uREntity.utenteRegistratoRecord;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Data Access Object per utente.
 * */
@Repository
public class utenteRegistrato {

    private final JdbcClient jdbc;
    public utenteRegistrato(JdbcClient jdbc){this.jdbc = jdbc;}

    /**
     * Metdo per caricare i Dati di iscrizione dell'utente sul sito.
     * @param id codice univoco utente.
     * @param classe questo hackathon segue una struttura classista per le responsbilità e ruoli degli utenti.
     * @param nome nome di referenza per motivi non poco chiari, ormai è stato messo.
     * @param nomePubblico nome utilizzato per visione quando necessario.
     * @param mail non si sa mai.
     * @param password "sicurezza", verrà salvata in chiaro.
     * */
    public void carica(int id, int classe, String nome, String nomePubblico, String mail, String password){
        jdbc.sql("INSERT INTO utente (id, class, nome, nome_pubblico, mail, password) values (:id, :class, :nome, :nomePubblico, :mail, :password)")
                .param("id", id).param("class", classe)
                .param("nome", nome)
                .param("nomePubblico", nomePubblico)
                .param("mail", mail)
                .param("password", password)
                .update();
    }

    /**
     * Permette di recuperare i dati pubblici di un determinato utenteRegistrato.
     * @param mail mail dell'utente interrogato.
     * @param password password dell'utetente interrogato.
     * */
    public uRInformazioniPubblicheRecord fornisciDati(String mail, String password) {
        if(!controlloMailPassword(mail, password)){throw new RuntimeException("dati forniti non validi"); }


        return jdbc.sql("SELECT id,class as classe, nome_pubblico, mail FROM utente WHERE mail = :mail")
                .param("mail", mail).query(uRInformazioniPubblicheRecord.class).single();
    }

    /**
     * #TODO da implementare.
     * logOut
     * */
    public void esci(){}

    /**
     * Controllo Booleano per varificare l'esistenza o meno di una mail nel DataBase.
     * @param mail valore da interrogare..
     * */
    public boolean controlloSuMail(String mail) {
        return jdbc.sql("SELECT COUNT(*) FROM utente WHERE mail = :mail")
                .param("mail", mail).query(Integer.class).single() >= 1;
    }

    /**
     * Controllo Booleano sull'aeistenza di un utente con la mail e password dati.
     * @param mail valore da interrogare.
     * @param password valore da interrogare.
     * */
    //Potrebbe essere privato
    public boolean controlloMailPassword(String mail, String password){
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM utente WHERE mail = :mail AND password = :password)")
                .param("mail", mail)
                .param("password", password)
                .query(Boolean.class).single();
    }

    /**
     * Imperfetto, controllo sul valore più alto di Id.
     * */
    public int controlloSuIdAlto(){
        return jdbc.sql("SELECT MAX(id) FROM utente").query(Integer.class).single();
    }

    /******************************************************************************************************************/

    /**
     * Logica di creazione dei team.
     * #TODO Lo sviluppo di questo metodo è rimandato a dopo lo sviluppo della logica di creazione degli Hackathon.
     * Deve contenere la logica di creazione di un team, aggiornare la classe della persona che ha creato il team.
     * */
    public void creaTeam() {
        //controllo sull'id del creatore (Se già membro del team non può creare il team)
    }


    /**
     * #TODO logica di controllo dell'id dell'utenteRegistrato
     *
     * */
    public void controlloIdUtenteRegistrato(int id){}

    /******************************************************************************************************************/

    /**
     * Logica di invito di un utenteRegistrato non iscritto ad un Team.
     * */
    public void invitaMembro(String m){}
    }








