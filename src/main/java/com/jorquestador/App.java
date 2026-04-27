package com.jorquestador;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.jorquestador.engine.*;
import com.jorquestador.nodes.*;
import java.util.Map;
import java.util.HashMap;

public class App {
    public static void main(String[] args) {
        // Initialize Javalin server
        Javalin app = Javalin.create(config -> {
            // Serve static files from src/main/resources/public
            config.staticFiles.add("/public", Location.CLASSPATH);
        }).start(8080);

        // API Status endpoint
        app.get("/api/status", ctx -> ctx.json("{\"status\":\"ok\", \"app\":\"jorquestador\"}"));
        
        Gson gson = new Gson();
        app.post("/api/run", ctx -> {
            JsonObject req = gson.fromJson(ctx.body(), JsonObject.class);
            String nodeType = req.get("nodeType").getAsString();
            JsonObject configJson = req.getAsJsonObject("config");
            
            Workflow workflow = new Workflow("wf-1", "Ad-hoc Web Workflow");
            Node node = null;
            
            if ("PrintNode".equals(nodeType)) {
                node = new PrintNode("n1", "Print");
            } else if ("McpNode".equals(nodeType)) {
                node = new McpNode("n1", "MCP Tool");
            }
            
            if (node != null) {
                java.lang.reflect.Type mapType = new TypeToken<Map<String, Object>>(){}.getType();
                Map<String, Object> configMap = gson.fromJson(configJson, mapType);
                if (configMap != null) {
                    node.configure(configMap);
                }
                workflow.addNode(node);
            }
            
            // For ad-hoc input data on MCP node
            Map<String, Object> runTimeInput = new HashMap<>();
            if (req.has("inputData")) {
                java.lang.reflect.Type mapType = new TypeToken<Map<String, Object>>(){}.getType();
                runTimeInput = gson.fromJson(req.getAsJsonObject("inputData"), mapType);
            }
            
            // Create a pseudo source node if inputData is provided
            if (!runTimeInput.isEmpty() && node != null) {
                Node source = new Node("src-node", "Input Source") {
                    public ExecutionResult execute(ExecutionContext context, Map<String, Object> input) {
                        return ExecutionResult.success(input);
                    }
                };
                // Set the runTimeInput as the config basically
                source.configure(runTimeInput);
                workflow.addNode(source);
                workflow.addConnection("src-node", "n1");
            }

            ExecutionContext executionContext = workflow.execute();
            
            Map<String, Object> response = new HashMap<>();
            response.put("runId", executionContext.getRunId());
            if (node != null) {
                response.put("output", executionContext.getNodeOutput(node.getId()));
            }
            ctx.json(response);
        });

        System.out.println("jorquestador Orchestrator started on http://localhost:8080");
    }
}
