package com.example.mini_nanofaas.bdd;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import net.bytebuddy.agent.utility.nullability.NeverNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class WorkflowExecutionSteps {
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
        context.setLastResult(mockMvc.perform(post("/v1/workflows").contentType(MediaType.APPLICATION_JSON).content(json)).andReturn());
    }






}
