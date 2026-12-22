package it.hackathonARA.rest;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configurazione di Spring MVC: decide quali indirizzi richiedono il token.
 * <ul>
 *   <li>{@code /api/pubblico/**}: operazioni del Visitatore (registrazione, accesso, consultazione), senza token;</li>
 *   <li>tutti gli altri {@code /api/**}: richiedono un token valido.</li>
 * </ul>
 *
 * @bce Boundary
 */
@Configuration
public class ConfigurazioneWeb implements WebMvcConfigurer {

    /** Prefisso comune a tutte le API. */
    public static final String API = "/api";

    /** Prefisso delle API accessibili senza token. */
    public static final String API_PUBBLICA = API + "/pubblico";

    private final InterceptorAutenticazione interceptorAutenticazione;

    /**
     * Crea la configurazione. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param interceptorAutenticazione interceptor che verifica il token
     */
    public ConfigurazioneWeb(InterceptorAutenticazione interceptorAutenticazione) {
        this.interceptorAutenticazione = interceptorAutenticazione;
    }

    /**
     * Registra il controllo del token su tutte le API tranne quelle pubbliche.
     *
     * @supporto Configurazione.
     * @param registro registro degli interceptor di Spring MVC
     */
    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(interceptorAutenticazione)
                .addPathPatterns(API + "/**")
                .excludePathPatterns(API_PUBBLICA + "/**");
    }
}
