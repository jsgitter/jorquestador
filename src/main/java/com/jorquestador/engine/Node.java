package com.jorquestador.engine;

import java.util.Map;
import java.util.HashMap;

public abstract class Node {
    protected String id;
    protected String name;
    protected Map<String, Object> configuration = new HashMap<>();

    public Node(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Map<String, Object> getConfiguration() { return configuration; }

    public void configure(Map<String, Object> config) {
        this.configuration.putAll(config);
    }

    public abstract ExecutionResult execute(ExecutionContext context, Map<String, Object> inputData) throws Exception;
}
