package com.jorquestador.engine;

import java.util.*;

public class Workflow {
    private final String id;
    private final String name;
    private final Map<String, Node> nodes = new HashMap<>();
    private final List<Connection> connections = new ArrayList<>();

    public Workflow(String id, String name) {
        this.id = id;
        this.name = name;
    }
    
    public String getId() { return id; }
    public String getName() { return name; }
    public Map<String, Node> getNodes() { return nodes; }
    public List<Connection> getConnections() { return connections; }

    public void addNode(Node node) {
        nodes.put(node.getId(), node);
    }

    public void addConnection(String sourceId, String targetId) {
        connections.add(new Connection(sourceId, targetId));
    }

    public ExecutionContext execute() {
        ExecutionContext context = new ExecutionContext(UUID.randomUUID().toString());
        
        Set<String> targetNodes = new HashSet<>();
        for (Connection c : connections) {
            targetNodes.add(c.getTargetNodeId());
        }
        
        Queue<String> queue = new LinkedList<>();
        for (String nodeId : nodes.keySet()) {
            if (!targetNodes.contains(nodeId)) {
                queue.add(nodeId);
            }
        }

        while (!queue.isEmpty()) {
            String currId = queue.poll();
            Node node = nodes.get(currId);
            
            Map<String, Object> inputData = new HashMap<>();
            for (Connection c : connections) {
                if (c.getTargetNodeId().equals(currId)) {
                    Map<String, Object> prevOutput = context.getNodeOutput(c.getSourceNodeId());
                    if (prevOutput != null) {
                        inputData.putAll(prevOutput);
                    }
                }
            }

            try {
                System.out.println("Executing node: " + node.getName() + " (" + currId + ")");
                ExecutionResult result = node.execute(context, inputData);
                if (result.isSuccess()) {
                    context.setNodeOutput(currId, result.getData());
                    
                    for (Connection c : connections) {
                        if (c.getSourceNodeId().equals(currId)) {
                            if (!queue.contains(c.getTargetNodeId())) {
                                queue.add(c.getTargetNodeId());
                            }
                        }
                    }
                } else {
                    System.err.println("Node " + currId + " failed: " + result.getError().getMessage());
                    break;
                }
            } catch (Exception e) {
                System.err.println("Error executing node " + currId);
                e.printStackTrace();
                break;
            }
        }
        return context;
    }
}
