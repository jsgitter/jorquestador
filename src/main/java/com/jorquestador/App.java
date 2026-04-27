package com.jorquestador;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

public class App {
    public static void main(String[] args) {
        // Initialize Javalin server
        Javalin app = Javalin.create(config -> {
            // Serve static files from src/main/resources/public
            config.staticFiles.add("/public", Location.CLASSPATH);
        }).start(8080);

        // API Status endpoint
        app.get("/api/status", ctx -> ctx.json("{\"status\":\"ok\", \"app\":\"jorquestador\"}"));
        
        System.out.println("jorquestador Orchestrator started on http://localhost:8080");
    }
}
