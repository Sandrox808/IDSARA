package it.hackathonARA.rest;

import it.hackathonARA.condiviso.ClasseUtente;
import it.hackathonARA.condiviso.eccezioni.CredenzialiNonValideException;
import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;
import it.hackathonARA.organizzatore.oRBoundary.OrganizzatoreBoundary;
import it.hackathonARA.organizzatore.oRBoundary.OrganizzatoreController;
import it.hackathonARA.team.tEntity.TeamRecord;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteInfoPubblicheRecord;
import it.hackathonARA.utenteVisitatore.uVBoundary.UtenteVisitatoreBoundary;
import it.hackathonARA.utenteVisitatore.uVBoundary.UtenteVisitatoreController;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.handler.MappedInterceptor;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test dello strato REST senza database: controller, controllo del token e traduzione
 * delle eccezioni in codici HTTP. Le Boundary sono simulate con Mockito.
 */
class ApiRestTest {

    private static final int ID_ORGANIZZATORE = 100000;
    private static final int ID_HACKATHON = 7;

    private final ServizioToken servizioToken = new ServizioToken(
            "segreto-dei-test-lungo-almeno-trentadue-caratteri", Duration.ofHours(8),
            Clock.fixed(Instant.parse("2026-12-14T12:00:00Z"), ZoneOffset.UTC));
    private final UtenteVisitatoreBoundary visitatore = mock(UtenteVisitatoreBoundary.class);
    private final OrganizzatoreBoundary organizzatore = mock(OrganizzatoreBoundary.class);

    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new UtenteVisitatoreController(visitatore, servizioToken),
                    new OrganizzatoreController(organizzatore))
            .setControllerAdvice(new GestoreErrori())
            .addInterceptors(new MappedInterceptor(new String[]{"/api/**"}, new String[]{"/api/pubblico/**"},
                    new InterceptorAutenticazione(servizioToken)))
            .build();

    private String bearer() {
        return "Bearer " + servizioToken.emetti(ID_ORGANIZZATORE);
    }

    @Test
    void lAccessoRestituisceUnTokenValido() throws Exception {
        when(visitatore.accedi("org@hackhub.it", "organizzatore")).thenReturn(
                new UtenteInfoPubblicheRecord(ID_ORGANIZZATORE, ClasseUtente.ORGANIZZATORE, "Org", "org@hackhub.it"));

        mvc.perform(post("/api/pubblico/accesso").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mail\":\"org@hackhub.it\",\"password\":\"organizzatore\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.utente.classe").value("ORGANIZZATORE"))
                .andExpect(jsonPath("$.token").isString());
    }

    @Test
    void credenzialiSbagliateDanno401() throws Exception {
        when(visitatore.accedi("org@hackhub.it", "sbagliata"))
                .thenThrow(new CredenzialiNonValideException("Mail o password non corrette."));

        mvc.perform(post("/api/pubblico/accesso").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mail\":\"org@hackhub.it\",\"password\":\"sbagliata\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.stato").value(401))
                .andExpect(jsonPath("$.errore").value("Mail o password non corrette."));
    }

    @Test
    void leApiPubblicheNonRichiedonoIlToken() throws Exception {
        mvc.perform(get("/api/pubblico/hackathon")).andExpect(status().isOk());
    }

    @Test
    void senzaTokenUnApiRiservataDa401() throws Exception {
        mvc.perform(post("/api/organizzatore/hackathon/" + ID_HACKATHON + "/avanzamento"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errore").value("Accesso richiesto: manca il token di autenticazione."));
        verify(organizzatore, never()).avanzaStato(anyInt(), anyInt());
    }

    @Test
    void unTokenAlteratoDa401() throws Exception {
        mvc.perform(post("/api/organizzatore/hackathon/" + ID_HACKATHON + "/avanzamento")
                        .header(HttpHeaders.AUTHORIZATION, bearer() + "x"))
                .andExpect(status().isUnauthorized());
        verify(organizzatore, never()).avanzaStato(anyInt(), anyInt());
    }

    @Test
    void lIdDelTokenArrivaAllaBoundary() throws Exception {
        when(organizzatore.avanzaStato(ID_ORGANIZZATORE, ID_HACKATHON)).thenReturn(StatoHackathon.IN_CORSO);

        mvc.perform(post("/api/organizzatore/hackathon/" + ID_HACKATHON + "/avanzamento")
                        .header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stato").value("IN_CORSO"));
    }

    @Test
    void leEccezioniDiDominioDiventanoCodiciHttp() throws Exception {
        String indirizzo = "/api/organizzatore/hackathon/" + ID_HACKATHON + "/avanzamento";
        when(organizzatore.avanzaStato(ID_ORGANIZZATORE, ID_HACKATHON))
                .thenThrow(new DatiNonValidiException("dati"))
                .thenThrow(new OperazioneNonConsentitaException("vietato"))
                .thenThrow(new RisorsaNonTrovataException("assente"));

        mvc.perform(post(indirizzo).header(HttpHeaders.AUTHORIZATION, bearer())).andExpect(status().isBadRequest());
        mvc.perform(post(indirizzo).header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.errore").value("vietato"));
        mvc.perform(post(indirizzo).header(HttpHeaders.AUTHORIZATION, bearer())).andExpect(status().isNotFound());
    }

    @Test
    void unCorpoMalformatoOUnCampoMancanteDanno400() throws Exception {
        String indirizzo = "/api/organizzatore/hackathon/" + ID_HACKATHON + "/vincitore";

        mvc.perform(post(indirizzo).header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON).content("{non json"))
                .andExpect(status().isBadRequest());
        mvc.perform(post(indirizzo).header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errore").value("Il campo 'idTeam' è obbligatorio."));
        verify(organizzatore, never()).proclamaVincitore(anyInt(), anyInt(), anyInt());
    }

    @Test
    void unIdNonNumericoNellIndirizzoDa400() throws Exception {
        mvc.perform(post("/api/organizzatore/hackathon/abc/avanzamento").header(HttpHeaders.AUTHORIZATION, bearer()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errore").value("Il parametro 'idHackathon' non è valido."));
    }

    @Test
    void laProclamazioneRestituisceIlVincitore() throws Exception {
        when(organizzatore.proclamaVincitore(ID_ORGANIZZATORE, ID_HACKATHON, 50)).thenReturn(new TeamRecord(50, "Alfa"));

        mvc.perform(post("/api/organizzatore/hackathon/" + ID_HACKATHON + "/vincitore")
                        .header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"idTeam\":50}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Alfa"));
    }

    @Test
    void unaCreazioneConCampiMancantiArrivaAlBuilder() throws Exception {
        when(organizzatore.creaHackathon(eq(ID_ORGANIZZATORE), any()))
                .thenThrow(new DatiNonValidiException("Il nome è obbligatorio. La dimensione massima del team deve essere almeno 1."));

        mvc.perform(post("/api/organizzatore/hackathon").header(HttpHeaders.AUTHORIZATION, bearer())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errore").value(containsString("dimensione massima")));
    }
}
