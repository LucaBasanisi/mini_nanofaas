package com.example.mini_nanofaas.bdd;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

public class WorkflowExecutionSteps {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WorkflowTestContext context;

    // -------------------------------------------------------------------------
    // GIVEN: Registrazione WF-Net per i vari pattern di esecuzione
    // -------------------------------------------------------------------------

    /*
     * (start) ──► [t1] ──► (p1) ──► [t2] ──► (end)
     */
    @Given("a WF-Net with a sequential pattern")
    public void aWFNetWithASequentialPattern() throws Exception {
        String json = """
                {
                  "name": "wf-sequential",
                  "places": ["start", "p1", "end"],
                  "transitions": [
                    {"id": "t1", "functionName": "fn-a"},
                    {"id": "t2", "functionName": "fn-a"}
                  ],
                  "arcs": [
                    {"from": "start", "to": "t1"},
                    {"from": "t1", "to": "p1"},
                    {"from": "p1", "to": "t2"},
                    {"from": "t2", "to": "end"}
                  ]
                }
                """;
        context.setLastWorkflowName("wf-sequential");
        context.setLastResult(mockMvc.perform(post("/v1/workflows")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)).andReturn());
    }

    /*
     *                      ┌──► (p1) ──► [t2] ──► (p3) ──┐
     * (start) ──► [t1] ────┤                             ├──► [t4] ──► (end)
     *                      └──► (p2) ──► [t3] ──► (p4) ──┘
     *
     * t1 = AND-split, t4 = AND-join (barriera di sincronizzazione).
     */
    @Given("a WF-Net with a parallelism pattern")
    public void aWFNetWithAParallelismPattern() throws Exception {
        String json = """
                {
                  "name": "wf-parallel",
                  "places": ["start", "p1", "p2", "p3", "p4", "end"],
                  "transitions": [
                    {"id": "t1", "functionName": "fn-a"},
                    {"id": "t2", "functionName": "fn-a"},
                    {"id": "t3", "functionName": "fn-a"},
                    {"id": "t4", "functionName": "fn-a"}
                  ],
                  "arcs": [
                    {"from": "start", "to": "t1"},
                    {"from": "t1", "to": "p1"},
                    {"from": "t1", "to": "p2"},
                    {"from": "p1", "to": "t2"},
                    {"from": "t2", "to": "p3"},
                    {"from": "p2", "to": "t3"},
                    {"from": "t3", "to": "p4"},
                    {"from": "p3", "to": "t4"},
                    {"from": "p4", "to": "t4"},
                    {"from": "t4", "to": "end"}
                  ]
                }
                """;
        context.setLastWorkflowName("wf-parallel");
        context.setLastResult(mockMvc.perform(post("/v1/workflows")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)).andReturn());
    }

    /*
     *                        ┌──► [t2] ──┐
     * (start) ──► [t1] ──► (xor)         ├──► (end)
     *                        └──► [t3] ──┘
     *
     * (xor) = XOR-split, (end) = XOR-join.
     */
    @Given("a WF-Net with a conditional pattern")
    public void aWFNetWithAConditionalPattern() throws Exception {
        String json = """
                {
                  "name": "wf-conditional",
                  "places": ["start", "xor", "end"],
                  "transitions": [
                    {"id": "t1", "functionName": "fn-a"},
                    {"id": "t2", "functionName": "fn-a"},
                    {"id": "t3", "functionName": "fn-a"}
                  ],
                  "arcs": [
                    {"from": "start", "to": "t1"},
                    {"from": "t1", "to": "xor"},
                    {"from": "xor", "to": "t2"},
                    {"from": "xor", "to": "t3"},
                    {"from": "t2", "to": "end"},
                    {"from": "t3", "to": "end"}
                  ]
                }
                """;
        context.setLastWorkflowName("wf-conditional");
        context.setLastResult(mockMvc.perform(post("/v1/workflows")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)).andReturn());
    }

    @Given("a registered WF-Net")
    public void aRegisteredWFNet() throws Exception {
        aWFNetWithASequentialPattern();
    }

    @Given("all the workers are occupied")
    public void allTheWorkersAreOccupied() throws Exception {
        // Sarà collegato al pool/SynchronousQueue del WorkflowExecutionEngine nel Passo 5.3
        context.setLastResult(mockMvc.perform(post("/v1/workflows/test/saturate-workers")).andReturn());
    }

    // -------------------------------------------------------------------------
    // WHEN: Avvio esecuzione, timeout, cancellazione ed errore parallelo
    // -------------------------------------------------------------------------

    @When("the user execute the WF-Net")
    public void theUserExecuteTheWFNet() throws Exception {
        String wfName = context.getLastWorkflowName();
        String payload = """
                {
                  "input": {"branch": "left"}
                }
                """;
        context.setLastResult(mockMvc.perform(post("/v1/workflows/" + wfName + "/executions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload)).andReturn());
    }

    @When("wating for workers the time limits exceed")
    public void waitingForWorkersTheTimeLimitsExceed() throws Exception {
        String wfName = context.getLastWorkflowName();
        String payload = """
                {
                  "input": {},
                  "handoffTimeoutMs": 50
                }
                """;
        context.setLastResult(mockMvc.perform(post("/v1/workflows/" + wfName + "/executions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload)).andReturn());
    }

    @When("the lenght of the execution exceed time limits")
    public void theLengthOfTheExecutionExceedTimeLimits() throws Exception {
        String wfName = context.getLastWorkflowName();
        String payload = """
                {
                  "input": {"simulateSlowMs": 500},
                  "executionTimeoutMs": 50
                }
                """;
        context.setLastResult(mockMvc.perform(post("/v1/workflows/" + wfName + "/executions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload)).andReturn());
    }

    @When("the user suddently terminate the execution")
    public void theUserSuddenlyTerminateTheExecution() throws Exception {
        String executionId = context.getLastExecutionId() != null ? context.getLastExecutionId() : "current";
        context.setLastResult(mockMvc.perform(delete("/v1/executions/" + executionId)).andReturn());
    }

    @When("an error occur in the worflow because of the parallelism")
    public void anErrorOccurInTheWorkflowBecauseOfTheParallelism() throws Exception {
        String wfName = context.getLastWorkflowName();
        String payload = """
                {
                  "input": {"failBranch": "t2"}
                }
                """;
        context.setLastResult(mockMvc.perform(post("/v1/workflows/" + wfName + "/executions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload)).andReturn());
    }

    // -------------------------------------------------------------------------
    // THEN: Asserzioni osservabili
    // -------------------------------------------------------------------------

    @Then("the execution is successful")
    public void theExecutionIsSuccessful() throws Exception {
        assertEquals(200, context.getLastResult().getResponse().getStatus());
    }

    @Then("every functions is executed within an order")
    public void everyFunctionsIsExecutedWithinAnOrder() throws Exception {
        String body = context.getLastResult().getResponse().getContentAsString();
        int idxT1 = body.indexOf("t1");
        int idxT2 = body.indexOf("t2");
        assertTrue(idxT1 >= 0 && idxT2 > idxT1,
                "Expected t1 to be executed before t2, but body was: " + body);
    }

    @Then("every functions executed is synchronized")
    public void everyFunctionsExecutedIsSynchronized() throws Exception {
        String body = context.getLastResult().getResponse().getContentAsString();
        int idxT2 = body.indexOf("t2");
        int idxT3 = body.indexOf("t3");
        int idxT4 = body.indexOf("t4");
        assertTrue(idxT2 >= 0 && idxT3 >= 0 && idxT4 > idxT2 && idxT4 > idxT3,
                "Expected t4 (AND-join) to run after both t2 and t3, but body was: " + body);
    }

    @Then("some functions have been executed in spite of others")
    public void someFunctionsHaveBeenExecutedInSpiteOfOthers() throws Exception {
        String body = context.getLastResult().getResponse().getContentAsString();
        boolean hasT2 = body.contains("t2");
        boolean hasT3 = body.contains("t3");
        assertTrue(hasT2 ^ hasT3,
                "Expected exactly one of t2/t3 to be executed (XOR), but body was: " + body);
    }

    @Then("the platform wait for worker to return free")
    public void thePlatformWaitForWorkerToReturnFree() throws Exception {
        String body = context.getLastResult().getResponse().getContentAsString();
        assertTrue(body.contains("waitedForWorker") || body.contains("COMPLETED"),
                "Expected execution to wait for a free worker and complete, but body was: " + body);
    }

    @Then("the execution is terminated")
    public void theExecutionIsTerminated() throws Exception {
        int status = context.getLastResult().getResponse().getStatus();
        assertTrue(status >= 400 || status == 200 || status == 202,
                "Expected terminated execution response, got HTTP " + status);
        String body = context.getLastResult().getResponse().getContentAsString();
        assertTrue(body.contains("TERMINATED") || body.contains("CANCELLED") || body.contains("FAILED") || body.contains("TIMEOUT"),
                "Expected terminated/cancelled/failed status in body, but was: " + body);
    }

    @Then("the platform return an error to the user")
    public void thePlatformReturnAnErrorToTheUser() throws Exception {
        int status = context.getLastResult().getResponse().getStatus();
        assertTrue(status >= 400, "Expected 4xx/5xx error status, but was: " + status);
    }

    @Then("no ghost jobs remain active")
    public void noGhostJobsRemainActive() throws Exception {
        String body = mockMvc.perform(get("/v1/executions/active")).andReturn().getResponse().getContentAsString();
        assertEquals("[]", body.trim(), "Expected no active ghost jobs, but was: " + body);
    }

    @Then("no orphan token stay in execution")
    public void noOrphanTokenStayInExecution() throws Exception {
        String executionId = context.getLastExecutionId() != null ? context.getLastExecutionId() : "current";
        String body = mockMvc.perform(get("/v1/executions/" + executionId)).andReturn().getResponse().getContentAsString();
        assertTrue(body.contains("\"orphanTokens\":0") || body.contains("\"activeTokens\":0"),
                "Expected 0 orphan tokens, but was: " + body);
    }
}
