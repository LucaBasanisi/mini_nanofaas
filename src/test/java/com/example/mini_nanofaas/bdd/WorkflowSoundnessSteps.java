package com.example.mini_nanofaas.bdd;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class WorkflowSoundnessSteps {
    @Autowired
    private MockMvc mockMvc;
    // MockMvc è l'equivalente di HttpClient, ovvero simula una richiesta HTTP reale su localhost
    // Però lo fa in memoria (senza aprire porte di rete)
    // mockMvc.perform(...)
    // Restituisce la risposta dentro un oggetto MvcResult.
    @Autowired
    private WorkflowTestContext context;

    // copia incollato da WorkflowRegistrationSteps
    @When("the developer registers a sound WF-Net")
    public void theDeveloperRegistersASoundWFNet() throws Exception {
        String json = """
                {
                  "name": "wf-sound",
                  "places": ["start", "end"],
                  "transitions": [{"id": "t1", "functionName": "fn-a"}],
                  "arcs": [
                    {"from": "start", "to": "t1"},
                    {"from": "t1", "to": "end"}
                  ]
                }
                """;
        // Salviamo "wf-sound" nel context: così lo step "is stored in the workflow catalog"
        // (scritto in WorkflowRegistrationSteps) andrà a cercare "wf-sound" e non "wf-valid".
        context.setLastWorkflowName("wf-sound");
        context.setLastResult(mockMvc.perform(post("/v1/workflows").contentType(MediaType.APPLICATION_JSON).content(json)).andReturn());
    }

    // Corretto "WF-NET" -> "WF-Net" per farlo combaciare esattamente con workflow_soundness.feature
    // (Cucumber distingue maiuscole e minuscole, quindi prima questo step non veniva riconosciuto).
    @When("the developer register a WF-Net with {string} problems")
    public void devRegisterWithProblem(String problem) throws Exception {
        String json = buildUnsoundWorkflowJson(problem);
        // inviamo la risposta con il json associato
        context.setLastResult(mockMvc.perform(post("/v1/workflows").contentType(MediaType.APPLICATION_JSON).content(json)).andReturn());
    }

    private String buildUnsoundWorkflowJson(String problem) {
        return switch (problem) {
            /*
             *                       ┌──────────────────────────────┐
             *                       │                              ▼
             * (start) ──► [t1] ──► (xor) ──► [t3] ──► (place1) ──► [t2] ──► (and) ──► [t6] ──► (end)
             *
             * t2 è un AND-join (richiede token sia in xor sia in place1):
             * dopo t1 -> t3 il token è in place1 e xor è vuoto => DEADLOCK.
             */
            case "deadlock" -> """
                {
                  "name": "wf-sound",
                  "places": ["start", "xor", "place1", "and", "end"],
                  "transitions": [{"id": "t1", "functionName": "fn-a"},
                                   {"id": "t2", "functionName": "fn-a"},
                                   {"id": "t3", "functionName": "fn-a"},
                                   {"id": "t6", "functionName": "fn-a"}],
                  "arcs": [
                    {"from": "start", "to": "t1"},
                    {"from": "t1", "to": "xor"},
                    {"from": "xor", "to": "t2"},
                    {"from": "t2", "to": "and"},
                    {"from": "xor", "to": "t3"},
                    {"from": "t3", "to": "place1"},
                    {"from": "place1", "to": "t2"},
                    {"from": "and", "to": "t6"},
                    {"from": "t6", "to": "end"}
                  ]
                }
                """;
            /*
             *                                  ┌──► (xor) ────► [t3] ──┐
             * (start) ──► [t1] ──► (and) ──► [t2]                      ├──► (end)
             *                                  └──► (place1) ─► [t4] ──┘
             *
             * t2 è un AND-split (genera 2 token), ma end è uno XOR-join:
             * al primo arrivo in end resta un token orfano, poi arriva il secondo token => MULTIPLE COMPLETION.
             */
            case "multiple completion" -> """
                {
                  "name": "wf-sound",
                  "places": ["start", "xor", "and", "place1", "end"],
                  "transitions": [{"id": "t1", "functionName": "fn-a"},
                                   {"id": "t2", "functionName": "fn-a"},
                                   {"id": "t3", "functionName": "fn-a"},
                                   {"id": "t4", "functionName": "fn-a"}],
                  "arcs": [
                    {"from": "start", "to": "t1"},
                    {"from": "t1", "to": "and"},
                    {"from": "and", "to": "t2"},
                    {"from": "t2", "to": "xor"},
                    {"from": "t2", "to": "place1"},
                    {"from": "xor", "to": "t3"},
                    {"from": "t3", "to": "end"},
                    {"from": "place1", "to": "t4"},
                    {"from": "t4", "to": "end"}
                  ]
                }
                """;
            /*
             *                       ┌───────── [t3] ◄── (place1) ◄──┐
             *                       ▼                               │
             * (start) ──► [t1] ──► (and) ──► [t2] ──────────────────┤
             *                                 └──► (place2) ──► [t4] ──► (end)
             *
             * t2 è un AND-split con ciclo tramite t3 verso (and):
             * ogni giro rimette 1 token in (and) e accumula +1 token in (place2) => UNBOUNDEDNESS (ω).
             */
            case "unboundedness" -> """
                {
                  "name": "wf-sound",
                  "places": ["start", "place1", "place2", "and", "end"],
                  "transitions": [{"id": "t1", "functionName": "fn-a"},
                                   {"id": "t2", "functionName": "fn-a"},
                                   {"id": "t3", "functionName": "fn-a"},
                                   {"id": "t4", "functionName": "fn-a"}],
                  "arcs": [
                    {"from": "start", "to": "t1"},
                    {"from": "t1", "to": "and"},
                    {"from": "and", "to": "t2"},
                    {"from": "t2", "to": "place1"},
                    {"from": "t2", "to": "place2"},
                    {"from": "place1", "to": "t3"},
                    {"from": "t3", "to": "and"},
                    {"from": "place2", "to": "t4"},
                    {"from": "t4", "to": "end"}
                  ]
                }
                """;
            /*
             *                       ┌──── [t3] ◄───┐
             *                       ▼              │
             * (start) ──► [t1] ──► (p1) ──► [t2] ──► (p2)
             *                        │                 │
             *                        └────► [t4] ◄─────┘
             *                                 │
             *                                 ▼
             *                               (end)
             *
             * Il token rimbalza all'infinito tra (p1) e (p2) tramite t2 e t3 senza creare nuovi token;
             * t4 è un AND-join che richiede sia p1 sia p2 contemporaneamente, quindi non scatta mai => LIVELOCK.
             */
            case "livelock" -> """
                {
                  "name": "wf-sound",
                  "places": ["start", "p1", "p2", "end"],
                  "transitions": [{"id": "t1", "functionName": "fn-a"},
                                   {"id": "t2", "functionName": "fn-a"},
                                   {"id": "t3", "functionName": "fn-a"},
                                   {"id": "t4", "functionName": "fn-a"}],
                  "arcs": [
                    {"from": "start", "to": "t1"},
                    {"from": "t1", "to": "p1"},
                    {"from": "p1", "to": "t2"},
                    {"from": "t2", "to": "p2"},
                    {"from": "p2", "to": "t3"},
                    {"from": "t3", "to": "p1"},
                    {"from": "p1", "to": "t4"},
                    {"from": "p2", "to": "t4"},
                    {"from": "t4", "to": "end"}
                  ]
                }
                """;
            /*
             * (start) ──► [t1] ──► (p1) ──► [t2] ──► (p2) ──► [t3] ──► (end)
             *                        │                 │                 ▲
             *                        └───► [t_dead] ◄──┘─────────────────┘
             *
             * La rete completa regolarmente via t1 -> t2 -> t3 (nessun deadlock né token orfani),
             * ma t_dead è un AND-join che richiede (p1) e (p2) pieni insieme:
             * essendoci sempre 1 solo token, t_dead non è mai abilitabile => DEAD TRANSITION.
             */
            case "dead transitions" -> """
                {
                  "name": "wf-sound",
                  "places": ["start", "p1", "p2", "end"],
                  "transitions": [{"id": "t1", "functionName": "fn-a"},
                                   {"id": "t2", "functionName": "fn-a"},
                                   {"id": "t3", "functionName": "fn-a"},
                                   {"id": "t_dead", "functionName": "fn-a"}],
                  "arcs": [
                    {"from": "start", "to": "t1"},
                    {"from": "t1", "to": "p1"},
                    {"from": "p1", "to": "t2"},
                    {"from": "t2", "to": "p2"},
                    {"from": "p2", "to": "t3"},
                    {"from": "t3", "to": "end"},
                    {"from": "p1", "to": "t_dead"},
                    {"from": "p2", "to": "t_dead"},
                    {"from": "t_dead", "to": "end"}
                  ]
                }
                """;
            default -> throw new IllegalArgumentException("Unknown problem: " + problem);
        };
    }


    @Then("the developer receives {string}")
    public void devReceiveString(String counterExample) throws Exception{
        String body = context.getLastResult().getResponse().getContentAsString();
        assertTrue(!body.isBlank() && body.contains("counterExample"), "Expected counterExample in body, but was: " + body);
    }

}
