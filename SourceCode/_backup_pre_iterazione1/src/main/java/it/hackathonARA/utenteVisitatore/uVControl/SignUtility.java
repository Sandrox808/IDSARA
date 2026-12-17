package it.hackathonARA.utenteVisitatore.uVControl;

/**
 * Logica di Business per SignIn,LogIn, LogOut
* */
public class SignUtility {
    private int id;
    private int idClass;
    private String nome;
    private String nomePubblico;
    private String mail;

    public SignUtility(){
        int idClass = 00;
    }

    public boolean SignIn(int id, String Classe, String nome, String nomePubblico, String mail){
        //Inizializzazione dei valori da salvare nella Persistenza
        this.id = id;
        this.nome = nome;
        this.nomePubblico = nomePubblico;
        this.mail = mail;

        //Security Check


        //Logica




        return false;
    }

}
