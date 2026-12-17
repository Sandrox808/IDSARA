package it.hackathonARA.utenteVisitatore.uVControl;

/**
 * Logica di Business della logica di SignIn.
 *
 * */
public class SignIn {
    private int id; //Generato da IdGenerator
    private int idClass;
    private String nome; //Fornito dall'utente
    private String nomePubblico; //Fornito dall'utente
    private String mail; //Fornito dall'utente
    private String password; //Fornito dall'utente
    public SignIn(String nome, String nomePubblico, String mail, String password){
        this.nome = nome;
        this.nomePubblico = nomePubblico;
        this.mail = mail.toLowerCase();
        this.password = password;

        //#Todo Generatore di id
        this.id = 111111;
    }

    private boolean controllo(){
         boolean n = nome != null;
         boolean nP = nomePubblico != null;
         boolean m = mail != null;

         if(!n && !nP && !m) {return false;}

        return true;
    }


}
