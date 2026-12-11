package com.example.mini_nanofaas.bdd;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;


public class WorkflowRegistrationSteps {







    //  le Step Definitions non devono contenere logica di business né dettagli SQL/HTTP
    //  fungono da traduttore dal linguaggio di dominio Gherkin alle chiamate verso l'API
    //  (POST /v1/workflows via MockMvc).


    //  Cucumber supporta le Cucumber Expressions ({string}, {int}, {word}) oppure
    //  espressioni regolari quando un parametro contiene più parole senza virgolette.
    //  Se aggiungo le "" a:
    // • When the developer registers a WF-Net with "<defect>"
    // • Then the registration is refused because "<reason>"
    // Così nelle Step Definitions posso usare la Cucumber Expression pulita {string} senza scrivere regex.
    // Questa cosa avrei dovuto "capirla" prima e infatti ora mi tocca modificare anche il resto delle .feature



    //  tra @Given, @When e @Then spesso serve condividere dei dati
    //  Invece di creare una base class di test, si usa la composizione (per esempio
    //  WorkflowTestContext annotato con @ScenarioScope o @Component resettato con @Before), garantendo
    //  l'isolamento tra uno scenario e l'altro.


    // Per modellare una WF-Net
    //  • Richiesta POST /v1/workflows:
    //      • name: nome del workflow (es. "sample-wf")
    //      • places: lista di ID dei posti (es. ["start", "end"])
    //      • transitions: lista di oggetti { "id": "t1", "functionName": "fn-a" } (collega ogni
    //      transizione a una funzione registrata nel catalogo)
    //      • arcs: lista di archi diretti { "from": "start", "to": "t1", "weight": 1 }
    //  • Risposte attese:
    //      • 201 Created se la WF-Net è valida (e GET /v1/workflows/{name} restituisce 200 OK).
    //      • 400 Bad Request se è malformata o referenzia una funzione inesistente, con il testo della
    //      reason nel body della risposta.



    @Autowired
    private MockMvc mockMvc;
    // MockMvc è l'equivalente di HttpClient, ovvero simula una richiesta HTTP reale su localhost
    // Però lo fa in memoria (senza aprire porte di rete)
    // mockMvc.perform(...)
    // Restituisce la risposta dentro un oggetto MvcResult.
    private MvcResult lastResult;

    // registra almeno "fn-a" (es. chiamando il tuo endpoint esistente di registrazione funzioni
    // via MockMvc o il service/repository delle funzioni).
    @Given("a function catalog with registered functions")
    public void aFunctionCatalogWithRegisteredFunctions() throws Exception {

    }

    @Given("a workflow catalog")
    public void aWorkflowCatalog() throws Exception {}

    // fa POST /v1/workflows con il JSON di una WF-Net minima valida (start -> t1(fn-a) -> end).
    @When("the developer registers a valid WF-Net")
    public void theDeveloperRegistersAValidWFNet() throws Exception {
        String json = """
                {
                  "name": "wf-valid",
                  "places": ["start", "end"],
                  "transitions": [{"id": "t1", "functionName": "fn-a"}],
                  "arcs": [
                    {"from": "start", "to": "t1"},
                    {"from": "t1", "to": "end"}
                  ]
                }
                """;
        lastResult = mockMvc.perform(post("/v1/workflows").contentType(MediaType.APPLICATION_JSON).content(json)).andReturn();
    }

    // usa un metodo helper privato con uno switch (defect) che genera il JSON con lo specifico
    // difetto degli 11 Examples e invia POST /v1/workflows.
    @When("the developer registers a WF-Net with {string}")
    public void theDeveloperRegistersAValidWFNet(String developerName) throws Exception {}

    // asserisce status 201
    @Then("the registration is successful")
    public void theRegistrationIsSuccessful() throws Exception {
        assertEquals(201, lastResult.getResponse().getStatus());
    }

    // fa GET /v1/workflows/{name} e asserisce status 200
    @Then("the WF-Net is stored in the workflow catalog")
    public void theWFNetIsStoredInTheWorkflowCatalog() throws Exception {
        //  2. Inviare una GET (nel @Then del catalogo):
        //  Chiami mockMvc.perform(get("/v1/workflows/" + workflowName)).andReturn().
    }

    // asserisce status 400 e che il body della risposta contenga reason
    @Then("the registration is refused because {string}")
    public void theRegistrationIsRefusedBecause(String developerName) throws Exception {}
}
