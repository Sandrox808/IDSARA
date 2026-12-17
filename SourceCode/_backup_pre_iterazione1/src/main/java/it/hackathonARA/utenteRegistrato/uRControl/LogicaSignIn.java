package it.hackathonARA.utenteRegistrato.uRControl;

import org.springframework.stereotype.Service;

/**
 * Logica di Iscrizione per un utenteVisitatore.
 * */
@Service
public class LogicaSignIn {

    //Definizioni statiche
    private final utenteRegistrato dao;
    private int classe;
    private int id = 100000;
    public LogicaSignIn(utenteRegistrato utente){this.dao = utente;}

    /**
     * Prende i dati forniti da un utenteVisitatore e crea un entità persistente nel DataBase.
     * Aggiunge ai dati forniti un codice identificativo che rappresenta un utenteRegistrato
     * @param nome nome di referenza per motivi non poco chiari, ormai è stato messo.
     * @param nomePubblico nome utilizzato per visione quando necessario.
     * @param mail non si sa mai.
     * @param password "sicurezza", verrà salvata in chiaro.
     * */
    public  boolean iscriviUtente(String nome, String nomePubblico, String mail, String password){
        if(dao.controlloSuMail(mail)){
            throw new RuntimeException("Mail già usata per un altro account.");
        }

        classe = 10;
        id = dao.controlloSuIdAlto() + 1;
        dao.carica(id, classe, nome, nomePubblico, mail, password );

        return true;
    }

}
