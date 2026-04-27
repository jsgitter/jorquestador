package com.jorquestador.engine;

public class Connection {
    private final String sourceNodeId;
    private final String targetNodeId;

    public Connection(String sourceNodeId, String targetNodeId) {
        this.sourceNodeId = sourceNodeId;
        this.targetNodeId = targetNodeId;
    }

    public String getSourceNodeId() { return sourceNodeId; }
    public String getTargetNodeId() { return targetNodeId; }
}
