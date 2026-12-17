package it.hackathonARA;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.Clock;

/**
 * Punto di avvio di HackHub.
 * <p>
 * Avvia il contesto Spring, che crea e collega tra loro Boundary, Control e DAO
 * (Entity) tramite dependency injection.
 */
@SpringBootApplication
public class Main {

    /**
     * Costruttore usato da Spring per creare la classe di configurazione.
     *
     * @supporto Costruttore.
     */
    public Main() {
    }

    /**
     * Avvia l'applicazione.
     *
     * @supporto Avvio dell'applicazione.
     * @param args argomenti da riga di comando, passati a Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    /**
     * Orologio usato dai Control per confrontare l'ora attuale con le scadenze degli hackathon.
     * <p>
     * È un bean (e non una chiamata diretta a {@code now()}) così che i test possano
     * sostituirlo con un orologio fisso.
     *
     * @supporto Configurazione.
     * @return l'orologio di sistema nel fuso orario predefinito
     */
    @Bean
    public Clock orologio() {
        return Clock.systemDefaultZone();
    }
}
