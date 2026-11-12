package cipherdesk.core;

import cipherdesk.exceptions.ToolException;

public interface SecurityTool {
    String getName();
    String getDescription();
    ToolResult run(ToolInput input) throws ToolException;
}