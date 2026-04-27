package com.jorquestador.nodes;

import com.jorquestador.engine.ExecutionContext;
import com.jorquestador.engine.ExecutionResult;
import com.jorquestador.engine.Node;
import java.util.Map;
import java.util.HashMap;

public class PrintNode extends Node {

    public PrintNode(String id, String name) {
        super(id, name);
    }

    @Override
    public ExecutionResult execute(ExecutionContext context, Map<String, Object> inputData) throws Exception {
        String message = (String) configuration.getOrDefault("message", "No message configured");
        
        // Also print inputs if available
        System.out.println("[PrintNode '" + name + "']: " + message);
        if (inputData != null && !inputData.isEmpty()) {
            System.out.println("  Inputs -> " + inputData);
        }

        Map<String, Object> output = new HashMap<>(inputData);
        output.put("printed_message", message);

        return ExecutionResult.success(output);
    }
}
