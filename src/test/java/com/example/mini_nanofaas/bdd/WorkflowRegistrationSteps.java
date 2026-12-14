package com.example.mini_nanofaas.bdd;

import com.example.mini_nanofaas.FunctionRegistry;
import com.example.mini_nanofaas.FunctionSpec;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;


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
    @Autowired
    private WorkflowTestContext context;

    // registra almeno "fn-a" (es. chiamando il tuo endpoint esistente di registrazione funzioni
    // via MockMvc o il service/repository delle funzioni).
    @Autowired private FunctionRegistry functionRegistry;
    @Given("a function catalog with registered functions")
    public void aFunctionCatalogWithRegisteredFunctions() throws Exception {
        // basta vedere i file FunctionRegistry.java e FunctionSpec.java
        FunctionSpec funzione = new FunctionSpec("fn-a", "inline-java", 1, 10);
        boolean risultato = functionRegistry.registerOrSaveFunction(funzione);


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
        context.setLastResult(mockMvc.perform(post("/v1/workflows").contentType(MediaType.APPLICATION_JSON).content(json)).andReturn());
    }

    // Questo è il test più importante. Con uno switch testiamo gli 11 esempi negativi
    // Domanda: per ciascuno degli 11 casi, qual è il grafo minimo (meno posti/transizioni/archi possibili) che esibisce esattamente
    // quel singolo difetto e nessun altro? Ad esempio, per node not on a path from i to o (diverso da isolated place),
    // che differenza topologica c'è tra un nodo isolato e un nodo connesso ma che non sta su alcun cammino
    // diretto i → o (es. un ramo morto / dead-end che parte da i ma non arriva a o)?
    @When("the developer registers a WF-Net with {string}")
    public void theDeveloperRegistersAValidWFNet(String defect) throws Exception {
        // chiamiamo lo switch con il metodo buildDefectiveWorkflowJson che ritorna il json associato al defect
        String json = buildDefectiveWorkflowJson(defect);
        // inviamo la risposta con il json associato
        context.setLastResult(mockMvc.perform(post("/v1/workflows").contentType(MediaType.APPLICATION_JSON).content(json)).andReturn());
    }

    private String buildDefectiveWorkflowJson(String defect) {
        return switch (defect) {
            case "no source place" -> """
            {
                "name": "wf-valid",
                    "places": ["start", "end"],
                "transitions": [{"id": "t1", "functionName": "fn-a"}],
                "arcs": [
                {"from": "start", "to": "t1"},
                {"from": "t1", "to": "start"},
                {"from": "t1", "to": "end"}
                  ]
            }""";
            case "multiple source places" -> """
            {
                "name": "wf-valid",
                    "places": ["start1", "start2", "end"],
                "transitions": [{"id": "t1", "functionName": "fn-a"}],
                "arcs": [
                {"from": "start1", "to": "t1"},
                {"from": "start2", "to": "t1"},
                {"from": "t1", "to": "end"}
                  ]
            }""";
            case "no sink place" -> """
            {
                "name": "wf-valid",
                    "places": ["start", "end"],
                "transitions": [{"id": "t1", "functionName": "fn-a"}],
                "arcs": [
                {"from": "start", "to": "t1"},
                {"from": "t1", "to": "end"},
                {"from": "end", "to": "t1"}
                  ]
            }""";
            case "multiple sink places" -> """
            {
                "name": "wf-valid",
                    "places": ["end1", "end2", "start"],
                "transitions": [{"id": "t1", "functionName": "fn-a"}],
                "arcs": [
                {"from": "start", "to": "t1"},
                {"from": "t1", "to": "end1"},
                {"from": "t1", "to": "end2"}
                  ]
            }""";
            case "no transitions" -> """
            {
                "name": "wf-valid",
                    "places": ["start", "end"],
                "transitions": [],
                "arcs": []
            }""";
            case "unknown function in transition" -> """
            {
                "name": "wf-valid",
                    "places": ["end", "place1", "start"],
                "transitions": [{"id": "t1", "functionName": "fn-a"},
                                {"id": "t2", "functionName": "fn-b"}],
                "arcs": [
                {"from": "start", "to": "t1"},
                {"from" : "t1", "to" : "place1"},
                {"from": "place1", "to": "t2"},
                {"from": "t2", "to": "end"}
                  ]
            }""";
            case "isolated place" -> """
            {
                "name": "wf-valid",
                    "places": ["start", "end", "place1"],
                "transitions": [{"id": "t1", "functionName": "fn-a"}],
                "arcs": [
                {"from": "start", "to": "t1"},
                {"from": "t1", "to": "end"}
                  ]
            }""";
            case "isolated transition" -> """
            {
                "name": "wf-valid",
                    "places": ["start", "end"],
                "transitions": [{"id": "t1", "functionName": "fn-a"},
                                {"id": "t2", "functionName": "fn-a"}],
                "arcs": [
                {"from": "start", "to": "t1"},
                {"from": "t1", "to": "end"}
                  ]
            }""";
            case "place-to-place arc" -> """
            {
                "name": "wf-valid",
                    "places": ["start", "end", "place1"],
                "transitions": [{"id": "t1", "functionName": "fn-a"}],
                "arcs": [
                {"from": "start", "to": "t1"},
                {"from": "t1", "to": "place1"},
                {"from": "place1", "to": "end"}
                  ]
            }""";
            case "node not on a path from i to o" -> """
            {
                "name": "wf-valid",
                    "places": ["end", "start", "dead"],
                "transitions": [{"id": "t1", "functionName": "fn-a"},
                                {"id": "t2", "functionName": "fn-a"}],
                "arcs": [
                {"from": "start", "to": "t1"},
                {"from": "t1", "to": "dead"},
                {"from": "dead", "to": "t2"},
                {"from": "t2", "to": "dead"},
                {"from": "t1", "to": "end"}
                  ]
            }""";
            case "transition-to-transition arc" -> """
            {
                "name": "wf-valid",
                    "places": ["start", "end"],
                "transitions": [{"id": "t1", "functionName": "fn-a"}],
                "arcs": [
                {"from": "start", "to": "t1"},
                {"from": "t1", "to": "t1"},
                {"from": "t1", "to": "end"}
                  ]
            }""";
            default -> throw new IllegalArgumentException("Unknow defect: " + defect);
        };
    }

    // asserisce status 201
    @Then("the registration is successful")
    public void theRegistrationIsSuccessful() throws Exception {
        assertEquals(201, context.getLastResult().getResponse().getStatus());
    }

    // fa GET /v1/workflows/{name} e asserisce status 200
    @Then("the WF-Net is stored in the workflow catalog")
    public void theWFNetIsStoredInTheWorkflowCatalog() throws Exception {
        // andReturn() ritorna un oggetto McvResult
        // Quindi devo anche usare getResponse().getStatus()
        assertEquals(200, mockMvc.perform(get("/v1/workflows/wf-valid")).andReturn().getResponse().getStatus());
    }

    // asserisce status 400 e che il body della risposta contenga reason
    @Then("the registration is refused because {string}")
    public void theRegistrationIsRefusedBecause(String reason) throws Exception {
        assertEquals(400, context.getLastResult().getResponse().getStatus());
        String body = context.getLastResult().getResponse().getContentAsString();
        assertTrue(body.contains(reason), "Expected body to contain: " + reason + " but was: " + body);
    }
}
