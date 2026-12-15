package com.example.mini_nanofaas.bdd;

import io.cucumber.spring.ScenarioScope;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MvcResult;

@Component
@ScenarioScope
public class WorkflowTestContext {
    private MvcResult lastResult;
    private String lastWorkflowName;
    private String lastExecutionId;

    public MvcResult getLastResult() {
        return lastResult;
    }

    public void setLastResult(MvcResult lastResult) {
        this.lastResult = lastResult;
    }

    public String getLastWorkflowName() {
        return lastWorkflowName;
    }

    public void setLastWorkflowName(String lastWorkflowName) {
        this.lastWorkflowName = lastWorkflowName;
    }

    public String getLastExecutionId() {
        return lastExecutionId;
    }

    public void setLastExecutionId(String lastExecutionId) {
        this.lastExecutionId = lastExecutionId;
    }

}
