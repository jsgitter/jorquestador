package com.jorquestador.mcp;

import com.google.gson.*;
import java.io.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A lightweight MCP Client that runs a local MCP server process
 * and communicates using JSON-RPC over stdio.
 */
public class McpClient {
    private final String[] command;
    private Process process;
    private BufferedReader reader;
    private BufferedWriter writer;
    private final AtomicInteger messageIdCounter = new AtomicInteger(1);
    private final Gson gson = new GsonBuilder().create();

    public McpClient(String... command) {
        this.command = command;
    }

    public void start() throws IOException {
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectError(ProcessBuilder.Redirect.INHERIT);
        this.process = pb.start();
        this.reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        this.writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
        
        // Basic init sequence (simplified for POC)
        JsonObject initParams = new JsonObject();
        initParams.addProperty("protocolVersion", "2024-11-05");
        
        JsonObject clientInfo = new JsonObject();
        clientInfo.addProperty("name", "jorquestador");
        clientInfo.addProperty("version", "1.0.0");
        initParams.add("clientInfo", clientInfo);
        
        JsonObject capabilities = new JsonObject();
        initParams.add("capabilities", capabilities);

        JsonObject initMsg = sendRequest("initialize", initParams);
        System.out.println("MCP Server initialized: " + initMsg.toString());
        
        // send notifications initialized
        JsonObject notification = new JsonObject();
        notification.addProperty("jsonrpc", "2.0");
        notification.addProperty("method", "notifications/initialized");
        String nStr = gson.toJson(notification);
        writer.write(nStr);
        writer.newLine();
        writer.flush();
    }

    public JsonObject sendRequest(String method, JsonObject params) throws IOException {
        int id = messageIdCounter.getAndIncrement();
        
        JsonObject req = new JsonObject();
        req.addProperty("jsonrpc", "2.0");
        req.addProperty("id", id);
        req.addProperty("method", method);
        if (params != null) {
            req.add("params", params);
        }

        String msg = gson.toJson(req);
        writer.write(msg);
        writer.newLine();
        writer.flush();

        // Very basic synchronous read
        // In a real implementation this should be async and multithreaded.
        String line = reader.readLine();
        if (line == null) {
            throw new IOException("MCP Server disconnected.");
        }
        return JsonParser.parseString(line).getAsJsonObject();
    }

    public JsonObject callTool(String name, JsonObject arguments) throws IOException {
        JsonObject params = new JsonObject();
        params.addProperty("name", name);
        params.add("arguments", arguments);
        return sendRequest("tools/call", params);
    }

    public void stop() {
        if (process != null && process.isAlive()) {
            process.destroy();
        }
    }
}
