package com.jorquestador.nodes;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.jorquestador.engine.ExecutionContext;
import com.jorquestador.engine.ExecutionResult;
import com.jorquestador.engine.Node;
import com.jorquestador.mcp.McpClient;

import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Type;

public class McpNode extends Node {
    private final Gson gson = new Gson();

    public McpNode(String id, String name) {
        super(id, name);
    }

    @Override
    public ExecutionResult execute(ExecutionContext context, Map<String, Object> inputData) throws Exception {
        String serverCommand = (String) configuration.get("serverCommand");
        String toolName = (String) configuration.get("toolName");

        if (serverCommand == null || toolName == null) {
            return ExecutionResult.failure(new IllegalArgumentException("serverCommand and toolName must be configured"));
        }

        String[] cmdArray = serverCommand.split(" ");
        McpClient mcpClient = new McpClient(cmdArray);
        
        try {
            mcpClient.start();
            
            // Build arguments
            JsonObject arguments = new JsonObject();
            if (inputData != null) {
                for (Map.Entry<String, Object> entry : inputData.entrySet()) {
                    arguments.add(entry.getKey(), gson.toJsonTree(entry.getValue()));
                }
            }

            System.out.println("[McpNode] Calling tool " + toolName + " via " + serverCommand);
            JsonObject response = mcpClient.callTool(toolName, arguments);

            Type mapType = new TypeToken<Map<String, Object>>() {}.getType();
            Map<String, Object> output = gson.fromJson(response.get("result"), mapType);

            if (output == null) {
                output = new HashMap<>();
            }
            return ExecutionResult.success(output);

        } finally {
            mcpClient.stop();
        }
    }
}
