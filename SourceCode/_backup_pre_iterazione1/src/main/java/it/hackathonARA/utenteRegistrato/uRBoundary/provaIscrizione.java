package it.hackathonARA.utenteRegistrato.uRBoundary;

import it.hackathonARA.utenteRegistrato.uRControl.LogicaLogIn;
import it.hackathonARA.utenteRegistrato.uRControl.LogicaSignIn;
import it.hackathonARA.utenteRegistrato.uREntity.uRInformazioniPubblicheRecord;
import it.hackathonARA.utenteRegistrato.uREntity.utenteRegistratoRecord;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class provaIscrizione implements CommandLineRunner {
    private final LogicaSignIn signIn;
    private final LogicaLogIn logIn;
    public provaIscrizione(LogicaSignIn signIn, LogicaLogIn logIn) {
        this.signIn = signIn;
        this.logIn = logIn;
    }

    @Override
    public void run(String... args) {
        /*
        boolean iscirzione = signIn.iscriviUtente("Paolo Limiti", "SprayParfum", "ccc@gmail.no", "possente");
        System.out.println("La scrittura ha avuto risultato " + iscirzione);
        */
        uRInformazioniPubblicheRecord accedi = logIn.accedi("ccc@gmail.no", "possente");

        System.out.println("utente" + accedi);
    }
}
