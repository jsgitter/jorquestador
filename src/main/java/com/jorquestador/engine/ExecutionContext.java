package com.jorquestador.engine;

import java.util.Map;
import java.util.HashMap;

public class ExecutionContext {
    private final String runId;
    private final Map<String, Map<String, Object>> nodeOutputs = new HashMap<>();
    private final Map<String, Object> globalVariables = new HashMap<>();

    public ExecutionContext(String runId) {
        this.runId = runId;
    }

    public String getRunId() { return runId; }

    public void setNodeOutput(String nodeId, Map<String, Object> data) {
        nodeOutputs.put(nodeId, data);
    }

    public Map<String, Object> getNodeOutput(String nodeId) {
        return nodeOutputs.get(nodeId);
    }

    public void setGlobalVariable(String key, Object value) {
        globalVariables.put(key, value);
    }

    public Object getGlobalVariable(String key) {
        return globalVariables.get(key);
    }
}
