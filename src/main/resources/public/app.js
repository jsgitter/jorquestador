document.addEventListener('DOMContentLoaded', () => {
    const nodeTypeSelect = document.getElementById('nodeType');
    const printConfig = document.getElementById('printConfig');
    const mcpConfig = document.getElementById('mcpConfig');
    const form = document.getElementById('workflowForm');
    const outputPanel = document.getElementById('outputPanel');
    const outputResult = document.getElementById('outputResult');

    nodeTypeSelect.addEventListener('change', (e) => {
        if (e.target.value === 'PrintNode') {
            printConfig.classList.remove('hidden');
            mcpConfig.classList.add('hidden');
        } else {
            printConfig.classList.add('hidden');
            mcpConfig.classList.remove('hidden');
        }
    });

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        
        const nodeType = nodeTypeSelect.value;
        const payload = { nodeType: nodeType, config: {} };

        if (nodeType === 'PrintNode') {
            payload.config.message = document.getElementById('printMessage').value;
        } else if (nodeType === 'McpNode') {
            payload.config.serverCommand = document.getElementById('mcpServerCmd').value;
            payload.config.toolName = document.getElementById('mcpToolName').value;
            try {
                const argsStr = document.getElementById('mcpArgs').value;
                payload.inputData = argsStr ? JSON.parse(argsStr) : {};
            } catch (err) {
                alert("Invalid JSON in MCP arguments");
                return;
            }
        }

        outputPanel.classList.remove('hidden');
        outputResult.textContent = 'Running workflow... please wait.';

        try {
            const response = await fetch('/api/run', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });
            const data = await response.json();
            outputResult.textContent = JSON.stringify(data, null, 2);
        } catch (error) {
            outputResult.textContent = 'Error: ' + error.message;
        }
    });
});
