package com.jorquestador.engine;

import java.util.Map;

public class ExecutionResult {
    private final boolean success;
    private final Map<String, Object> data;
    private final Exception error;

    private ExecutionResult(boolean success, Map<String, Object> data, Exception error) {
        this.success = success;
        this.data = data;
        this.error = error;
    }

    public static ExecutionResult success(Map<String, Object> data) {
        return new ExecutionResult(true, data, null);
    }

    public static ExecutionResult failure(Exception error) {
        return new ExecutionResult(false, null, error);
    }

    public boolean isSuccess() { return success; }
    public Map<String, Object> getData() { return data; }
    public Exception getError() { return error; }
}
