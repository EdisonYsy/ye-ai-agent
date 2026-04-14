package com.ye.yeaiagent.tools;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TerminalOperationToolTest {

    @Test
    void executeTerminalCommand() {
        TerminalOperationTool terminalOperationTool = new TerminalOperationTool();
        String operation = "ls -l";
        String result = terminalOperationTool.executeTerminalCommand(operation);
        Assertions.assertNotNull(result);
    }
}